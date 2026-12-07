package memento;

import attributes.Price;
import delivery.Delivery;
import discounts.CashbackDiscount;
import discounts.Discount;
import discounts.FreeDeliveryDiscount;
import discounts.GiftDiscount;
import discounts.PercentDiscount;
import factories.*;
import mediator.DeliveryService;
import orders.Order;
import orders.OrderManager;
import orders.OrderStatus;
import products.Product;
import products.Smartphone;
import warehouse.Warehouse;

import java.time.LocalDateTime;
import java.util.*;

public class ShopSystem {
    public interface RestoreObserver {
        void onStateRestored(ShopMemento memento);
    }

    private final Warehouse warehouse;
    private final OrderManager orderManager;
    private final DeliveryService deliveryService;
    private final List<Discount> activeDiscounts = new ArrayList<>();
    private final List<RestoreObserver> restoreObservers = new ArrayList<>();

    private ShopSettingsData settings;
    private final Map<String, ProductFactory> factories = new HashMap<>();

    public ShopSystem(Warehouse warehouse,
                      OrderManager orderManager,
                      DeliveryService deliveryService,
                      ShopSettingsData initialSettings) {
        this.warehouse = Objects.requireNonNull(warehouse, "warehouse не может быть null");
        this.orderManager = Objects.requireNonNull(orderManager, "orderManager не может быть null");
        this.deliveryService = Objects.requireNonNullElseGet(deliveryService, DeliveryService::new);
        this.settings = initialSettings != null
                ? initialSettings.copy()
                : new ShopSettingsData(
                orderManager.getMaxActiveOrdersPerCustomer(),
                warehouse.getMaxSize(),
                "pickup",
                "Москва",
                20.0
        );

        factories.put("smartphone", new SmartphoneFactory());
        factories.put("laptop", new LaptopFactory());
        factories.put("jacket", new JacketFactory());
        factories.put("bread", new BreadFactory());
        factories.put("milk", new MilkFactory());
        factories.put("tshirt", new TShirtFactory());
    }

    public void subscribeRestoreObserver(RestoreObserver observer) {
        if (observer != null && !restoreObservers.contains(observer)) {
            restoreObservers.add(observer);
        }
    }

    public void notifyObservers() {
        ShopMemento snapshot = createMemento();
        for (RestoreObserver observer : new ArrayList<>(restoreObservers)) {
            observer.onStateRestored(snapshot);
        }
    }

    public void addDiscount(Discount discount) {
        if (discount != null) {
            activeDiscounts.add(discount);
        }
    }

    public List<Discount> getActiveDiscounts() {
        return Collections.unmodifiableList(activeDiscounts);
    }

    public ShopSettingsData getSettings() {
        return settings.copy();
    }

    public ShopMemento createMemento() {
        List<ProductData> productsData = new ArrayList<>();
        List<WarehouseStockData> stockData = new ArrayList<>();

        Map<Integer, Product> catalogById = new LinkedHashMap<>();
        for (Product p : warehouse) {
            catalogById.putIfAbsent(p.getId(), p);
            stockData.add(new WarehouseStockData(
                    warehouse.getName(),
                    p.getId(),
                    p.getQuantity().getValue()
            ));
        }

        for (Order order : orderManager.getOrders()) {
            for (Product item : order.getItems()) {
                catalogById.putIfAbsent(item.getId(), item);
            }
        }

        for (Product p : catalogById.values()) {
            productsData.add(new ProductData(
                    p.getId(),
                    p.getName(),
                    p.getCategory(),
                    p.getPrice().getValue(),
                    p.getWeight().getValue(),
                    "MergeIt",
                    "type=" + p.getClass().getSimpleName()
            ));
        }

        List<OrderData> ordersData = new ArrayList<>();
        for (Order order : orderManager.getOrders()) {
            List<OrderItemData> itemDtos = new ArrayList<>();
            for (Product item : order.getItems()) {
                itemDtos.add(new OrderItemData(
                        item.getId(),
                        item.getName(),
                        item.getCategory(),
                        item.getWeight().getValue(),
                        item.getQuantity().getValue(),
                        item.getPrice().getValue()
                ));
            }
            String deliveryType = order.getDelivery() != null ? order.getDelivery().getName() : settings.getDefaultDeliveryType();
            List<String> discountNames = new ArrayList<>();
            for (Discount d : order.getAppliedDiscounts()) {
                discountNames.add(d.getDescription());
            }
            ordersData.add(new OrderData(
                    order.getId(),
                    order.getCustomer(),
                    order.getRegion(),
                    itemDtos,
                    order.getStatus().name(),
                    deliveryType,
                    discountNames,
                    order.getItemsPriceAfterDiscounts(),
                    order.getCashbackEarned(),
                    order.isFreeDelivery(),
                    LocalDateTime.now().toString()
            ));
        }

        List<DiscountData> discountDtos = new ArrayList<>();
        for (Discount d : activeDiscounts) {
            discountDtos.add(toDiscountData(d));
        }

        ShopSettingsData currentSettings = new ShopSettingsData(
                orderManager.getMaxActiveOrdersPerCustomer(),
                warehouse.getMaxSize(),
                settings.getDefaultDeliveryType(),
                settings.getRegion(),
                settings.getVatRate()
        );

        String checksum = FileValidator.computeSha256Hex(currentSettings.getRegion() + ":" + productsData.size() + ":" + ordersData.size());
        return new ShopMemento(
                productsData,
                stockData,
                ordersData,
                discountDtos,
                currentSettings,
                ShopMemento.CURRENT_VERSION,
                checksum
        );
    }

    public void restore(ShopMemento memento) {
        if (memento == null) {
            throw new IllegalArgumentException("снимок состояния не может быть null");
        }

        Warehouse newWarehouse = new Warehouse(
                warehouse.getName(),
                Math.max(memento.getShopSettings().getWarehouseLoadLimit(), Math.max(1, memento.getWarehouseStock().size())),
                warehouse.getLogger()
        );

        Map<Integer, Product> restoredProductsById = new LinkedHashMap<>();
        for (ProductData pd : memento.getProductsData()) {
            Product created = instantiateProductWithId(pd, 0);
            restoredProductsById.put(created.getId(), created);
        }

        for (WarehouseStockData sd : memento.getWarehouseStock()) {
            Product base = restoredProductsById.get(sd.getProductId());
            if (base != null) {
                Product stockProduct = instantiateProductWithId(
                        new ProductData(
                                base.getId(),
                                base.getName(),
                                base.getCategory(),
                                base.getPrice().getValue(),
                                base.getWeight().getValue(),
                                "MergeIt",
                                "type=" + base.getClass().getSimpleName()
                        ),
                        sd.getQuantity()
                );
                newWarehouse.addProduct(stockProduct);
            }
        }

        OrderManager newOrderManager = new OrderManager(
                memento.getShopSettings().getMaxActiveOrders(),
                1000,
                orderManager.getLogger()
        );

        List<Order> restoredOrders = new ArrayList<>();
        double recalculatedTurnover = 0.0;
        Set<String> restoredCustomers = new LinkedHashSet<>();
        Map<String, Integer> activeByCustomer = new HashMap<>();

        for (OrderData od : memento.getOrdersData()) {
            List<Product> orderItems = new ArrayList<>();
            for (OrderItemData oid : od.getItems()) {
                ProductData templatePd = new ProductData(
                        oid.getProductId(),
                        oid.getProductName(),
                        oid.getCategory(),
                        oid.getPriceAtOrder(),
                        oid.getWeight(),
                        "MergeIt",
                        ""
                );
                orderItems.add(instantiateProductWithId(templatePd, oid.getQuantity()));
            }

            OrderStatus status = OrderStatus.valueOf(od.getStatus());
            Order order = new Order(od.getId(), od.getCustomer(), orderItems, od.getRegion(), status);
            order.setFreeDelivery(od.isFreeDelivery());
            order.addCashback(od.getCashbackEarned());
            order.setItemsPriceAfterDiscounts(od.getItemsPriceAfterDiscounts());

            Delivery delivery = deliveryService.createDelivery(od.getDeliveryType());
            if (delivery.isAvailable(order)) {
                order.assignDeliveryQuietly(delivery);
            }

            for (String desc : od.getAppliedDiscounts()) {
                order.recordAppliedDiscountDescription(desc);
            }

            order.subscribe(newOrderManager);
            restoredOrders.add(order);
            restoredCustomers.add(od.getCustomer());

            if (status == OrderStatus.PAID || status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
                recalculatedTurnover += order.getTotalPrice();
            }
            if (status != OrderStatus.CANCELLED && status != OrderStatus.DELIVERED) {
                activeByCustomer.put(od.getCustomer(), activeByCustomer.getOrDefault(od.getCustomer(), 0) + 1);
            }
        }

        newOrderManager.replaceState(restoredOrders, restoredCustomers, activeByCustomer, recalculatedTurnover);

        List<Discount> restoredDiscounts = new ArrayList<>();
        for (DiscountData dd : memento.getActiveDiscounts()) {
            if (dd.isActive()) {
                restoredDiscounts.add(fromDiscountData(dd));
            }
        }

        warehouse.replaceProducts(newWarehouse);
        orderManager.replaceState(
                newOrderManager.getOrders(),
                restoredCustomers,
                activeByCustomer,
                recalculatedTurnover
        );
        activeDiscounts.clear();
        activeDiscounts.addAll(restoredDiscounts);
        settings = memento.getShopSettings().copy();

        notifyObservers();
    }

    private Product instantiateProductWithId(ProductData pd, int quantity) {
        String cat = pd.getCategory() != null ? pd.getCategory().toLowerCase() : "";
        String lowerName = pd.getName() != null ? pd.getName().toLowerCase() : "";
        ProductFactory factory;
        if (cat.contains("electronics")) {
            factory = lowerName.contains("laptop") || lowerName.contains("macbook")
                    ? new LaptopFactory()
                    : new SmartphoneFactory();
        } else if (cat.contains("clothing")) {
            factory = lowerName.contains("jacket") ? new JacketFactory() : new TShirtFactory();
        } else if (cat.contains("food")) {
            factory = lowerName.contains("milk") ? new MilkFactory() : new BreadFactory();
        } else {
            factory = new SmartphoneFactory();
        }

        Product created = factory.createProductWithId(
                pd.getId(),
                pd.getName(),
                pd.getPrice(),
                quantity,
                pd.getWeight()
        );
        if (created == null) {
            created = new Smartphone(pd.getName(), pd.getPrice(), quantity, pd.getWeight());
        }
        created.setPrice(new Price(pd.getPrice()));
        return created;
    }

    private DiscountData toDiscountData(Discount discount) {
        if (discount instanceof PercentDiscount pd) {
            return new DiscountData("percent", pd.getPercent(), 0.0, "", true, "2099-12-31");
        }
        if (discount instanceof CashbackDiscount cd) {
            return new DiscountData("cashback", 0.0, cd.getPercent(), "", true, "2099-12-31");
        }
        if (discount instanceof FreeDeliveryDiscount) {
            return new DiscountData("free_delivery", 0.0, 0.0, "", true, "2099-12-31");
        }
        if (discount instanceof GiftDiscount gd) {
            return new DiscountData("gift", 0.0, 0.0, gd.getGiftTemplate().getName(), true, "2099-12-31");
        }
        return new DiscountData("custom", 0.0, 0.0, discount.getDescription(), true, "2099-12-31");
    }

    private Discount fromDiscountData(DiscountData dd) {
        return switch (dd.getType().toLowerCase()) {
            case "percent" -> new PercentDiscount(dd.getPercent());
            case "cashback" -> new CashbackDiscount(dd.getCashbackRate());
            case "free_delivery" -> new FreeDeliveryDiscount();
            case "gift" -> new GiftDiscount(new Smartphone(dd.getGiftName(), 0, 1, 0.1));
            default -> new PercentDiscount(dd.getPercent() > 0 ? dd.getPercent() : 5.0);
        };
    }
}
package facade;

import commands.Command;
import commands.CommandHistory;
import discounts.CashbackDiscount;
import discounts.Discount;
import discounts.FreeDeliveryDiscount;
import discounts.PercentDiscount;
import factories.*;
import handlers.ErrorHandler;
import handlers.Handler;
import logging.ILogger;
import logging.LogEvent;
import logging.LogLevel;
import logging.LoggingProxy;
import mediator.DeliveryService;
import mediator.ShopMediator;
import memento.*;
import orders.Order;
import orders.OrderManager;
import products.PriceManager;
import products.Product;
import warehouse.Warehouse;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ShopFacade {
    private final Warehouse warehouse;
    private final OrderManager orderManager;
    private final ShopMediator mediator;
    private final CommandHistory history;
    private final ILogger logger;
    private final PriceManager priceManager;
    private final ErrorHandler errorHandler;
    private final ShopSystem shopSystem;
    private final ShopSaver shopSaver;
    private final ShopLoader shopLoader;
    private final Map<String, ProductFactory> factories = new HashMap<>();
    private Handler chainHead;

    public ShopFacade(Warehouse warehouse,
                      OrderManager orderManager,
                      ShopMediator mediator,
                      CommandHistory history,
                      LoggingProxy logger) {
        this.warehouse = warehouse;
        this.orderManager = orderManager;
        this.mediator = mediator;
        this.history = history;
        this.logger = Objects.requireNonNullElseGet(logger, LoggingProxy::new);
        this.priceManager = new PriceManager(this.logger);
        this.errorHandler = new ErrorHandler(this.logger);
        ShopSettingsData defaultSettings = new ShopSettingsData(
                orderManager.getMaxActiveOrdersPerCustomer(),
                warehouse.getMaxSize(),
                "pickup",
                "Москва",
                20.0
        );
        this.shopSystem = new ShopSystem(warehouse, orderManager, new DeliveryService(), defaultSettings);
        this.shopSaver = new ShopSaver();
        this.shopLoader = new ShopLoader();

        factories.put("smartphone", new SmartphoneFactory());
        factories.put("laptop", new LaptopFactory());
        factories.put("jacket", new JacketFactory());
        factories.put("bread", new BreadFactory());
        factories.put("milk", new MilkFactory());
        factories.put("tshirt", new TShirtFactory());
    }

    public ShopSystem getShopSystem() {
        return shopSystem;
    }

    public ILogger getLogger() {
        return logger;
    }

    public void setChainHead(Handler chainHead) {
        this.chainHead = chainHead;
    }

    public String setLogger(String loggerSpec) {
        if (logger instanceof LoggingProxy proxy) {
            proxy.setLoggerFromString(loggerSpec);
            return "логгер переключён на: " + loggerSpec;
        }
        return "текущий логгер не поддерживает переключение";
    }

    public String setLogFormat(String formatName) {
        if (logger instanceof LoggingProxy proxy) {
            proxy.setFormatterFromString(formatName);
            return "формат логирования переключён на: " + formatName;
        }
        logger.setFormatter(logging.ILogFormatter.createFormatter(formatName));
        return "формат логирования переключён на: " + formatName;
    }

    public String addProduct(String type, String name, int price, int quantity, double weight) {
        ProductFactory factory = factories.get(type.toLowerCase());
        if (factory == null) {
            throw new IllegalArgumentException("неизвестный тип товара: " + type);
        }
        Product product = factory.createProduct(name, price, quantity, weight);
        warehouse.addProduct(product);
        mediator.onProductAdded(product);
        return "товар добавлен: " + product;
    }

    public String changePrice(int productId, int newPrice) {
        Product product = warehouse.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("товар #" + productId + " не найден");
        }
        priceManager.changePrice(product, newPrice, "user");
        mediator.onProductChanged(productId, "новая цена = " + newPrice);
        return "цена товара #" + productId + " изменена на " + newPrice;
    }

    public String changeQuantity(int productId, int delta) {
        Product product = warehouse.findById(productId);
        if (product == null) {
            throw new IllegalArgumentException("товар #" + productId + " не найден");
        }
        product.changeQuantity(delta);
        mediator.onProductChanged(productId, "изменение количества на " + delta);
        return "количество товара #" + productId + " изменено на " + delta +
                " (остаток: " + product.getQuantity().getValue() + ")";
    }

    public String moveProduct(int productId, String targetLocation) {
        warehouse.moveProduct(productId, targetLocation);
        mediator.onProductChanged(productId, "перемещён в " + targetLocation);
        return "товар #" + productId + " перемещён в '" + targetLocation + "'";
    }

    public String removeProduct(int productId) {
        mediator.onProductRemoved(productId);
        warehouse.removeById(productId);
        return "товар #" + productId + " удалён со склада";
    }

    public String listProducts() {
        StringBuilder sb = new StringBuilder("список товаров на складе:\n");
        boolean empty = true;
        for (Product p : warehouse) {
            empty = false;
            sb.append("  ").append(p).append("\n");
        }
        if (empty) {
            sb.append("  (склад пуст)\n");
        }
        return sb.toString().trim();
    }

    public String createOrder(String customer, List<Integer> productIds, String deliveryType, String region) {
        Order order = mediator.createOrder(customer, productIds, deliveryType, region);
        for (Discount discount : shopSystem.getActiveDiscounts()) {
            order.applyDiscount(discount);
        }
        return "создан " + order;
    }

    public String
    activateDiscount(String type, double value) {
        Discount discount = switch (type.toLowerCase()) {
            case "percent" -> new PercentDiscount(value);
            case "cashback" -> new CashbackDiscount(value);
            case "free_delivery", "freedelivery" -> new FreeDeliveryDiscount();
            default -> throw new IllegalArgumentException("неизвестный тип скидки: " + type);
        };
        shopSystem.addDiscount(discount);
        return "активирована скидка: " + discount.getDescription();
    }

    public String cancelOrder(int orderId) {
        mediator.cancelOrder(orderId);
        return "заказ #" + orderId + " отменён";
    }

    public String confirmPayment(int orderId) {
        mediator.confirmPayment(orderId);
        return "оплата заказа #" + orderId + " подтверждена";
    }

    public String shipOrder(int orderId) {
        mediator.shipOrder(orderId);
        return "заказ #" + orderId + " отправлен";
    }

    public String listOrders() {
        StringBuilder sb = new StringBuilder("список заказов:\n");
        List<Order> orders = orderManager.getOrders();
        if (orders.isEmpty()) {
            sb.append("  (заказов нет)\n");
        } else {
            for (Order o : orders) {
                sb.append("  ").append(o).append("\n");
            }
        }
        return sb.toString().trim();
    }

    public String getStatistics() {
        return mediator.getStatistics() + ", активных скидок=" + shopSystem.getActiveDiscounts().size();
    }

    public String saveShop(String filename) {
        shopSaver.save(shopSystem, filename);
        logger.log(new LogEvent(
                LogLevel.INFO,
                LogEvent.SOURCE_SAVE,
                "Состояние магазина сохранено в файл: " + filename
        ));
        return "состояние сохранено в файл: " + filename;
    }

    public String loadShop(String filename) {
        if (!FileValidator.validate(filename)) {
            logger.log(new LogEvent(
                    LogLevel.ERROR,
                    LogEvent.SOURCE_LOAD,
                    "Ошибка валидации файла сохранения: " + filename
            ));
            throw new IllegalArgumentException("файл '" + filename + "' не прошёл проверку сигнатуры, версии или контрольной суммы");
        }
        ShopMemento memento = shopLoader.load(filename);
        shopSystem.restore(memento);
        logger.log(new LogEvent(
                LogLevel.INFO,
                LogEvent.SOURCE_LOAD,
                "Состояние магазина успешно загружено из файла: " + filename
        ));
        return "состояние загружено из файла: " + filename;
    }

    public String executeCommand(Command command) {
        if (command == null) {
            return "команда не задана";
        }
        try {
            String result = command.execute();
            history.push(command);
            return result;
        } catch (RuntimeException e) {
            errorHandler.reportError("выполнение команды " + command.getClass().getSimpleName(), e);
            return "ошибка: " + e.getMessage();
        }
    }

    public String processInput(String input) {
        if (input == null || input.isBlank()) {
            return "пустой ввод";
        }
        String trimmed = input.trim();
        logger.log(new LogEvent(LogLevel.INFO, LogEvent.SOURCE_USER, trimmed));

        if (chainHead == null) {
            errorHandler.reportError("цепочка обработчиков не настроена");
            return "цепочка обработчиков не настроена";
        }
        boolean handled = chainHead.handle(trimmed);
        if (!handled) {
            String msg = "неизвестная команда или неверный формат: " + trimmed;
            errorHandler.reportError(msg);
            return msg;
        }
        return "обработка завершена";
    }
}
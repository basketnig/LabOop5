package memento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ShopMemento {
    public static final int CURRENT_VERSION = 1;

    private final List<ProductData> productsData;
    private final List<WarehouseStockData> warehouseStock;
    private final List<OrderData> ordersData;
    private final List<DiscountData> activeDiscounts;
    private final ShopSettingsData shopSettings;
    private final int version;
    private final String checksum;

    public ShopMemento(List<ProductData> productsData,
                       List<WarehouseStockData> warehouseStock,
                       List<OrderData> ordersData,
                       List<DiscountData> activeDiscounts,
                       ShopSettingsData shopSettings,
                       int version,
                       String checksum) {
        this.productsData = deepCopyProducts(productsData);
        this.warehouseStock = deepCopyStock(warehouseStock);
        this.ordersData = deepCopyOrders(ordersData);
        this.activeDiscounts = deepCopyDiscounts(activeDiscounts);
        this.shopSettings = shopSettings != null
                ? shopSettings.copy()
                : new ShopSettingsData(3, 50, "pickup", "Москва", 20.0);
        this.version = version;
        this.checksum = Objects.requireNonNullElse(checksum, "");
    }

    private static List<ProductData> deepCopyProducts(List<ProductData> source) {
        List<ProductData> copy = new ArrayList<>();
        if (source != null) {
            for (ProductData item : source) {
                if (item != null) {
                    copy.add(item.copy());
                }
            }
        }
        return Collections.unmodifiableList(copy);
    }

    private static List<WarehouseStockData> deepCopyStock(List<WarehouseStockData> source) {
        List<WarehouseStockData> copy = new ArrayList<>();
        if (source != null) {
            for (WarehouseStockData item : source) {
                if (item != null) {
                    copy.add(item.copy());
                }
            }
        }
        return Collections.unmodifiableList(copy);
    }

    private static List<OrderData> deepCopyOrders(List<OrderData> source) {
        List<OrderData> copy = new ArrayList<>();
        if (source != null) {
            for (OrderData item : source) {
                if (item != null) {
                    copy.add(item.copy());
                }
            }
        }
        return Collections.unmodifiableList(copy);
    }

    private static List<DiscountData> deepCopyDiscounts(List<DiscountData> source) {
        List<DiscountData> copy = new ArrayList<>();
        if (source != null) {
            for (DiscountData item : source) {
                if (item != null) {
                    copy.add(item.copy());
                }
            }
        }
        return Collections.unmodifiableList(copy);
    }

    public List<ProductData> getProductsData() {
        return deepCopyProducts(productsData);
    }

    public List<WarehouseStockData> getWarehouseStock() {
        return deepCopyStock(warehouseStock);
    }

    public List<OrderData> getOrdersData() {
        return deepCopyOrders(ordersData);
    }

    public List<DiscountData> getActiveDiscounts() {
        return deepCopyDiscounts(activeDiscounts);
    }

    public ShopSettingsData getShopSettings() {
        return shopSettings.copy();
    }

    public int getVersion() {
        return version;
    }

    public String getChecksum() {
        return checksum;
    }
}
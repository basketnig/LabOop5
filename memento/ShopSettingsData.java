package memento;

import java.util.Objects;

public class ShopSettingsData {
    private final int maxActiveOrders;
    private final int warehouseLoadLimit;
    private final String defaultDeliveryType;
    private final String region;
    private final double vatRate;

    public ShopSettingsData(int maxActiveOrders,
                            int warehouseLoadLimit,
                            String defaultDeliveryType,
                            String region,
                            double vatRate) {
        this.maxActiveOrders = maxActiveOrders;
        this.warehouseLoadLimit = warehouseLoadLimit;
        this.defaultDeliveryType = Objects.requireNonNullElse(defaultDeliveryType, "pickup");
        this.region = Objects.requireNonNullElse(region, "Москва");
        this.vatRate = vatRate;
    }

    public ShopSettingsData copy() {
        return new ShopSettingsData(maxActiveOrders, warehouseLoadLimit, defaultDeliveryType, region, vatRate);
    }

    public int getMaxActiveOrders() {
        return maxActiveOrders;
    }

    public int getWarehouseLoadLimit() {
        return warehouseLoadLimit;
    }

    public String getDefaultDeliveryType() {
        return defaultDeliveryType;
    }

    public String getRegion() {
        return region;
    }

    public double getVatRate() {
        return vatRate;
    }
}
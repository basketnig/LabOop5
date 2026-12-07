package memento;

import java.util.Objects;

public class WarehouseStockData {
    private final String warehouseId;
    private final int productId;
    private final int quantity;

    public WarehouseStockData(String warehouseId, int productId, int quantity) {
        this.warehouseId = Objects.requireNonNullElse(warehouseId, "Main");
        this.productId = productId;
        this.quantity = quantity;
    }

    public WarehouseStockData copy() {
        return new WarehouseStockData(warehouseId, productId, quantity);
    }

    public String getWarehouseId() {
        return warehouseId;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }
}
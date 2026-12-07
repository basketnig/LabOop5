package memento;

import java.util.Objects;

public class OrderItemData {
    private final int productId;
    private final String productName;
    private final String category;
    private final double weight;
    private final int quantity;
    private final int priceAtOrder;

    public OrderItemData(int productId,
                         String productName,
                         String category,
                         double weight,
                         int quantity,
                         int priceAtOrder) {
        this.productId = productId;
        this.productName = Objects.requireNonNullElse(productName, "");
        this.category = Objects.requireNonNullElse(category, "");
        this.weight = weight;
        this.quantity = quantity;
        this.priceAtOrder = priceAtOrder;
    }

    public OrderItemData copy() {
        return new OrderItemData(productId, productName, category, weight, quantity, priceAtOrder);
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getWeight() {
        return weight;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getPriceAtOrder() {
        return priceAtOrder;
    }
}
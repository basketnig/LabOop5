package memento;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class OrderData {
    private final int id;
    private final String customer;
    private final String region;
    private final List<OrderItemData> items;
    private final String status;
    private final String deliveryType;
    private final List<String> appliedDiscounts;
    private final double itemsPriceAfterDiscounts;
    private final double cashbackEarned;
    private final boolean freeDelivery;
    private final String createdAt;

    public OrderData(int id,
                     String customer,
                     String region,
                     List<OrderItemData> items,
                     String status,
                     String deliveryType,
                     List<String> appliedDiscounts,
                     double itemsPriceAfterDiscounts,
                     double cashbackEarned,
                     boolean freeDelivery,
                     String createdAt) {
        this.id = id;
        this.customer = Objects.requireNonNullElse(customer, "");
        this.region = Objects.requireNonNullElse(region, "Москва");
        List<OrderItemData> copiedItems = new ArrayList<>();
        if (items != null) {
            for (OrderItemData item : items) {
                if (item != null) {
                    copiedItems.add(item.copy());
                }
            }
        }
        this.items = Collections.unmodifiableList(copiedItems);
        this.status = Objects.requireNonNullElse(status, "PENDING");
        this.deliveryType = Objects.requireNonNullElse(deliveryType, "pickup");
        this.appliedDiscounts = appliedDiscounts != null
                ? List.copyOf(appliedDiscounts)
                : List.of();
        this.itemsPriceAfterDiscounts = itemsPriceAfterDiscounts;
        this.cashbackEarned = cashbackEarned;
        this.freeDelivery = freeDelivery;
        this.createdAt = Objects.requireNonNullElse(createdAt, "");
    }

    public OrderData copy() {
        return new OrderData(
                id,
                customer,
                region,
                items,
                status,
                deliveryType,
                appliedDiscounts,
                itemsPriceAfterDiscounts,
                cashbackEarned,
                freeDelivery,
                createdAt
        );
    }

    public int getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public String getRegion() {
        return region;
    }

    public List<OrderItemData> getItems() {
        return items;
    }

    public String getStatus() {
        return status;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public List<String> getAppliedDiscounts() {
        return appliedDiscounts;
    }

    public double getItemsPriceAfterDiscounts() {
        return itemsPriceAfterDiscounts;
    }

    public double getCashbackEarned() {
        return cashbackEarned;
    }

    public boolean isFreeDelivery() {
        return freeDelivery;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
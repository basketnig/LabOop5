package commands;

import facade.ShopFacade;
import java.util.List;

public class CreateOrderCommand extends Command {
    private final String customer;
    private final List<Integer> items;
    private final String deliveryType;
    private final String region;

    public CreateOrderCommand(ShopFacade facade, String customer, List<Integer> items, String deliveryType, String region) {
        super(facade);
        this.customer = customer;
        this.items = items;
        this.deliveryType = deliveryType;
        this.region = region;
    }

    @Override
    public String execute() {
        return facade.createOrder(customer, items, deliveryType, region);
    }
}
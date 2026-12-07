package handlers;

import commands.CreateOrderCommand;
import facade.ShopFacade;
import java.util.ArrayList;
import java.util.List;

public class CreateOrderHandler extends Handler {
    public CreateOrderHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.toLowerCase().startsWith("create order ");
    }

    @Override
    protected void process(String input) {
        List<String> parts = tokenizeWithQuotes(input);
        if (parts.size() < 6) {
            System.out.println("формат: create order \"<Customer>\" <id1,id2,...> <deliveryType> <region>");
            return;
        }
        try {
            String customer = parts.get(2);
            String[] rawIds = parts.get(3).split(",");
            List<Integer> ids = new ArrayList<>();
            for (String rawId : rawIds) {
                String trimmed = rawId.trim();
                if (!trimmed.isEmpty()) {
                    ids.add(Integer.parseInt(trimmed));
                }
            }
            if (ids.isEmpty()) {
                System.out.println("ошибка: укажите хотя бы один ID товара");
                return;
            }
            String deliveryType = parts.get(4);
            String region = parts.get(5).trim();
            if (region.isEmpty()) {
                System.out.println("ошибка: укажите регион");
                return;
            }
            facade.executeCommand(new CreateOrderCommand(facade, customer, ids, deliveryType, region));
        } catch (NumberFormatException e) {
            System.out.println("ошибка: ID товаров должны быть целыми числами");
        }
    }
}
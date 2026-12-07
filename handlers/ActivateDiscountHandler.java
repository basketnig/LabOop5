package handlers;

import commands.ActivateDiscountCommand;
import facade.ShopFacade;

public class ActivateDiscountHandler extends Handler {
    public ActivateDiscountHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.toLowerCase().startsWith("activate discount ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length < 4) {
            System.out.println("формат: activate discount <percent|cashback|free_delivery> <value>");
            return;
        }
        try {
            String type = parts[2];
            double value = Double.parseDouble(parts[3]);
            facade.executeCommand(new ActivateDiscountCommand(facade, type, value));
        } catch (NumberFormatException e) {
            System.out.println("ошибка: значение скидки должно быть числом");
        }
    }
}

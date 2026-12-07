package handlers;

import commands.SaveShopCommand;
import facade.ShopFacade;

public class SaveShopHandler extends Handler {
    public SaveShopHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        String lower = input.toLowerCase();
        return lower.equals("save") || lower.startsWith("save ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            System.out.println("формат: save <filename>");
            return;
        }
        facade.executeCommand(new SaveShopCommand(facade, parts[1].trim()));
    }
}
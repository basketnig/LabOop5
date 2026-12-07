package handlers;

import commands.LoadShopCommand;
import facade.ShopFacade;

public class LoadShopHandler extends Handler {
    public LoadShopHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        String lower = input.toLowerCase();
        return lower.equals("load") || lower.startsWith("load ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            System.out.println("формат: load <filename>");
            return;
        }
        facade.executeCommand(new LoadShopCommand(facade, parts[1].trim()));
    }
}
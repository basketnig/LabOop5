package handlers;

import commands.MoveProductCommand;
import facade.ShopFacade;

public class MoveProductHandler extends Handler {
    public MoveProductHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.toLowerCase().startsWith("move product ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length < 5 || !parts[3].equalsIgnoreCase("to")) {
            System.out.println("формат: move product <productId> to <target>");
            return;
        }
        int id = Integer.parseInt(parts[2]);
        String target = parts[4];
        facade.executeCommand(new MoveProductCommand(facade, id, target));
    }
}

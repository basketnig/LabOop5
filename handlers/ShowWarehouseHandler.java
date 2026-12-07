package handlers;

import commands.ShowProductsCommand;
import facade.ShopFacade;

public class ShowWarehouseHandler extends Handler {
    public ShowWarehouseHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.equalsIgnoreCase("show warehouse");
    }

    @Override
    protected void process(String input) {
        String result = facade.executeCommand(new ShowProductsCommand(facade));
        System.out.println(result);
    }
}
package handlers;

import commands.ShowProductsCommand;
import facade.ShopFacade;

public class ShowProductsHandler extends Handler {
    public ShowProductsHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.equalsIgnoreCase("show products");
    }

    @Override
    protected void process(String input) {
        String result = facade.executeCommand(new ShowProductsCommand(facade));
        System.out.println(result);
    }
}

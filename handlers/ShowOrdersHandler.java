package handlers;

import commands.ShowOrdersCommand;
import facade.ShopFacade;

public class ShowOrdersHandler extends Handler {
    public ShowOrdersHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.equalsIgnoreCase("show orders");
    }

    @Override
    protected void process(String input) {
        String result = facade.executeCommand(new ShowOrdersCommand(facade));
        System.out.println(result);
    }
}

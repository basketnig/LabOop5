package handlers;

import commands.ShowStatisticsCommand;
import facade.ShopFacade;

public class ShowStatisticsHandler extends Handler {
    public ShowStatisticsHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        return input.equalsIgnoreCase("show statistics");
    }

    @Override
    protected void process(String input) {
        String result = facade.executeCommand(new ShowStatisticsCommand(facade));
        System.out.println(result);
    }
}

package commands;

import facade.ShopFacade;

public class LoadShopCommand extends Command {
    private final String filename;

    public LoadShopCommand(ShopFacade facade, String filename) {
        super(facade);
        this.filename = filename;
    }

    @Override
    public String execute() {
        return facade.loadShop(filename);
    }
}
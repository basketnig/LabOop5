package commands;

import facade.ShopFacade;

public class SaveShopCommand extends Command {
    private final String filename;

    public SaveShopCommand(ShopFacade facade, String filename) {
        super(facade);
        this.filename = filename;
    }

    @Override
    public String execute() {
        return facade.saveShop(filename);
    }
}
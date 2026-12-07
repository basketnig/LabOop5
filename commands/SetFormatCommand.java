package commands;

import facade.ShopFacade;

public class SetFormatCommand extends Command {
    private final String formatName;

    public SetFormatCommand(ShopFacade facade, String formatName) {
        super(facade);
        this.formatName = formatName;
    }

    @Override
    public String execute() {
        return facade.setLogFormat(formatName);
    }
}
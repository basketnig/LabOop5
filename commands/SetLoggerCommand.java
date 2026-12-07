package commands;

import facade.ShopFacade;

public class SetLoggerCommand extends Command {
    private final String loggerSpec;

    public SetLoggerCommand(ShopFacade facade, String loggerSpec) {
        super(facade);
        this.loggerSpec = loggerSpec;
    }

    @Override
    public String execute() {
        return facade.setLogger(loggerSpec);
    }
}
package handlers;

import commands.SetLoggerCommand;
import facade.ShopFacade;

public class SetLoggerHandler extends Handler {
    public SetLoggerHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        String lower = input.toLowerCase();
        return lower.equals("set_logger") || lower.startsWith("set_logger ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            System.out.println("формат: set_logger <console|file <путь>|null>");
            return;
        }
        facade.executeCommand(new SetLoggerCommand(facade, parts[1].trim()));
    }
}

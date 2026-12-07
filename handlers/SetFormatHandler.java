package handlers;

import commands.SetFormatCommand;
import facade.ShopFacade;

public class SetFormatHandler extends Handler {
    public SetFormatHandler(ShopFacade facade) {
        super(facade);
    }

    @Override
    protected boolean canHandle(String input) {
        String lower = input.toLowerCase();
        return lower.equals("set_format") || lower.startsWith("set_format ");
    }

    @Override
    protected void process(String input) {
        String[] parts = input.trim().split("\\s+", 2);
        if (parts.length < 2 || parts[1].isBlank()) {
            System.out.println("формат: set_format <text|json|csv>");
            return;
        }
        facade.executeCommand(new SetFormatCommand(facade, parts[1].trim()));
    }
}

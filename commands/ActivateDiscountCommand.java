package commands;

import facade.ShopFacade;

public class ActivateDiscountCommand extends Command {
    private final String discountType;
    private final double value;

    public ActivateDiscountCommand(ShopFacade facade, String discountType, double value) {
        super(facade);
        this.discountType = discountType;
        this.value = value;
    }

    @Override
    public String execute() {
        return facade.activateDiscount(discountType, value);
    }
}

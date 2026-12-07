package memento;

import java.util.Objects;

public class DiscountData {
    private final String type;
    private final double percent;
    private final double cashbackRate;
    private final String giftName;
    private final boolean active;
    private final String validUntil;

    public DiscountData(String type,
                        double percent,
                        double cashbackRate,
                        String giftName,
                        boolean active,
                        String validUntil) {
        this.type = Objects.requireNonNullElse(type, "percent");
        this.percent = percent;
        this.cashbackRate = cashbackRate;
        this.giftName = Objects.requireNonNullElse(giftName, "");
        this.active = active;
        this.validUntil = Objects.requireNonNullElse(validUntil, "2099-12-31");
    }

    public DiscountData copy() {
        return new DiscountData(type, percent, cashbackRate, giftName, active, validUntil);
    }

    public String getType() {
        return type;
    }

    public double getPercent() {
        return percent;
    }

    public double getCashbackRate() {
        return cashbackRate;
    }

    public String getGiftName() {
        return giftName;
    }

    public boolean isActive() {
        return active;
    }

    public String getValidUntil() {
        return validUntil;
    }
}
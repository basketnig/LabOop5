package products;

import attributes.Price;
import logging.ILogger;
import logging.LogEvent;
import logging.LogLevel;

public class PriceManager {
    private final ILogger logger;

    public PriceManager(ILogger logger) {
        this.logger = logger;
    }

    public void changePrice(Product product, int newPriceValue, String actor) {
        if (product == null) {
            throw new IllegalArgumentException("товар не найден");
        }
        int oldPrice = product.getPrice().getValue();
        product.setPrice(new Price(newPriceValue));
        String user = (actor == null || actor.isBlank()) ? "system" : actor;
        if (logger != null) {
            logger.log(new LogEvent(
                    LogLevel.INFO,
                    LogEvent.SOURCE_PRICE,
                    String.format("price change: %s old=%d new=%d (user: %s)",
                            product.getName(), oldPrice, newPriceValue, user)
            ));
        }
    }
}
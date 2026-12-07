package handlers;

import logging.ILogger;
import logging.LogEvent;
import logging.LogLevel;

public class ErrorHandler {
    private final ILogger logger;

    public ErrorHandler(ILogger logger) {
        this.logger = logger;
    }

    public void reportError(String context, Exception ex) {
        String details = (ex != null && ex.getMessage() != null && !ex.getMessage().isBlank())
                ? ex.getMessage()
                : (ex != null ? ex.getClass().getSimpleName() : "неизвестная ошибка");
        String fullMessage = (context == null || context.isBlank())
                ? "ERROR: " + details
                : "ERROR: " + context + " — " + details;
        if (logger != null) {
            logger.log(new LogEvent(LogLevel.ERROR, LogEvent.SOURCE_ERROR, fullMessage));
        }
    }

    public void reportError(String message) {
        if (logger != null) {
            logger.log(new LogEvent(LogLevel.ERROR, LogEvent.SOURCE_ERROR, "ERROR: " + message));
        }
    }
}
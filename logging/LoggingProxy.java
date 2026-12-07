package logging;

import java.util.Objects;

public class LoggingProxy implements ILogger {
    private ILogger currentLogger;
    private ILogFormatter formatter;

    public LoggingProxy() {
        this(new ConsoleLogger(), new TextFormatter());
    }

    public LoggingProxy(ILogLoggerOrDefault initialLogger, ILogFormatter initialFormatter) {
        this(initialLogger != null ? initialLogger.logger : new ConsoleLogger(), initialFormatter);
    }

    public LoggingProxy(ILogger initialLogger, ILogFormatter initialFormatter) {
        this.formatter = Objects.requireNonNullElseGet(initialFormatter, TextFormatter::new);
        this.currentLogger = Objects.requireNonNullElseGet(initialLogger, () -> new ConsoleLogger(this.formatter));
        this.currentLogger.setFormatter(this.formatter);
    }

    public ILogger getCurrentLogger() {
        return currentLogger;
    }

    public ILogFormatter getFormatter() {
        return formatter;
    }

    public void setLogger(ILogger newLogger) {
        ILogger target = Objects.requireNonNullElseGet(newLogger, NullLogger::new);
        if (target == this) {
            throw new IllegalArgumentException("LoggingProxy не может делегировать сам себе");
        }
        if (this.currentLogger != null && this.currentLogger != target && this.currentLogger instanceof FileLogger) {
            this.currentLogger.close();
        }
        this.currentLogger = target;
        this.currentLogger.setFormatter(this.formatter);
    }

    @Override
    public void setFormatter(ILogFormatter newFormatter) {
        this.formatter = Objects.requireNonNullElseGet(newFormatter, TextFormatter::new);
        if (this.currentLogger != null) {
            this.currentLogger.setFormatter(this.formatter);
        }
    }

    public void setLoggerFromString(String typeAndArg) {
        if (typeAndArg == null || typeAndArg.isBlank()) {
            throw new IllegalArgumentException("Не задан тип логгера");
        }
        String[] tokens = typeAndArg.trim().split("\\s+", 2);
        String loggerType = tokens[0].toLowerCase();
        switch (loggerType) {
            case "console" -> setLogger(new ConsoleLogger(this.formatter));
            case "null", "none", "off" -> setLogger(new NullLogger());
            case "file" -> {
                if (tokens.length < 2 || tokens[1].isBlank()) {
                    throw new IllegalArgumentException("Для файлового логгера укажите путь к файлу: set_logger file <path>");
                }
                setLogger(new FileLogger(tokens[1].trim(), this.formatter));
            }
            default -> throw new IllegalArgumentException("Неизвестный тип логгера: " + loggerType);
        }
    }

    public void setFormatterFromString(String formatType) {
        setFormatter(ILogFormatter.createFormatter(formatType));
    }

    @Override
    public void log(LogEvent event) {
        if (event == null || currentLogger == null) {
            return;
        }
        currentLogger.setFormatter(this.formatter);
        currentLogger.log(event);
    }

    @Override
    public void close() {
        if (currentLogger != null && currentLogger != this) {
            currentLogger.close();
        }
    }

    public record ILogLoggerOrDefault(ILogger logger) { }
}
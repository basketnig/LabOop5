package logging;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class LogEvent {
    public static final String SOURCE_USER = "USER";
    public static final String SOURCE_ORDER = "ORDER";
    public static final String SOURCE_PRICE = "PRICE";
    public static final String SOURCE_WAREHOUSE = "WAREHOUSE";
    public static final String SOURCE_ERROR = "ERROR";
    public static final String SOURCE_SAVE = "SAVE";
    public static final String SOURCE_LOAD = "LOAD";

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final String timestamp;
    private final LogLevel level;
    private final String source;
    private final String message;

    public LogEvent(String timestamp, LogLevel level, String source, String message) {
        this.timestamp = (timestamp == null || timestamp.isBlank()) ? getCurrentTimestamp() : timestamp;
        this.level = Objects.requireNonNullElse(level, LogLevel.INFO);
        this.source = Objects.requireNonNullElse(source, SOURCE_USER);
        this.message = Objects.requireNonNullElse(message, "");
    }

    public LogEvent(LogLevel level, String source, String message) {
        this(getCurrentTimestamp(), level, source, message);
    }

    public static String getCurrentTimestamp() {
        return LocalDateTime.ofInstant(Instant.now(), ZoneOffset.UTC).format(ISO_FORMATTER);
    }

    public String getTimestamp() {
        return timestamp;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getSource() {
        return source;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return String.format("[%s] [%s] [%s] %s", timestamp, level, source, message);
    }
}
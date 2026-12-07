package logging;

public interface ILogFormatter {
    String format(LogEvent event);

    static ILogFormatter createFormatter(String type) {
        if (type == null) {
            return new TextFormatter();
        }
        return switch (type.trim().toLowerCase()) {
            case "text", "plain" -> new TextFormatter();
            case "json" -> new JsonFormatter();
            case "csv" -> new CsvFormatter();
            default -> throw new IllegalArgumentException("неизвестный формат логирования: " + type);
        };
    }
}

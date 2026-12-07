package logging;

public class CsvFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        if (event == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(sanitizeField(event.getTimestamp())).append(';')
                .append(sanitizeField(event.getLevel().name())).append(';')
                .append(sanitizeField(event.getSource())).append(';')
                .append(sanitizeField(event.getMessage()));
        return sb.toString();
    }

    private String sanitizeField(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(';', ' ')
                .replace('\r', ' ')
                .replace('\n', ' ')
                .trim();
    }
}
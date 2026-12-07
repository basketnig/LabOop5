package logging;

public class TextFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        if (event == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('[').append(event.getTimestamp()).append("] ")
                .append('[').append(event.getLevel()).append("] ")
                .append('[').append(event.getSource()).append("] ")
                .append(event.getMessage());
        return sb.toString();
    }
}
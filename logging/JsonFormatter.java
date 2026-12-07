package logging;

public class JsonFormatter implements ILogFormatter {
    @Override
    public String format(LogEvent event) {
        if (event == null) {
            return "{}";
        }
        StringBuilder sb = new StringBuilder();
        sb.append('{')
                .append("\"timestamp\":\"").append(escapeJson(event.getTimestamp())).append("\",")
                .append("\"level\":\"").append(escapeJson(event.getLevel().name())).append("\",")
                .append("\"source\":\"").append(escapeJson(event.getSource())).append("\",")
                .append("\"message\":\"").append(escapeJson(event.getMessage())).append("\"")
                .append('}');
        return sb.toString();
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\' -> escaped.append("\\\\");
                case '"' -> escaped.append("\\\"");
                case '\n' -> escaped.append("\\n");
                case '\r' -> escaped.append("\\r");
                case '\t' -> escaped.append("\\t");
                case '\b' -> escaped.append("\\b");
                case '\f' -> escaped.append("\\f");
                default -> {
                    if (c < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
                }
            }
        }
        return escaped.toString();
    }
}

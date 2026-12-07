package logging;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LogEntryParser {
    private static final Pattern TEXT_PATTERN =
            Pattern.compile("^\\[([^]]+)]\\s+\\[([^]]+)]\\s+\\[([^]]+)]\\s+(.*)$");

    public LogEvent parseTextLine(String line) {
        if (line == null || line.isBlank()) {
            throw new IllegalArgumentException("Пустая строка лога");
        }
        Matcher matcher = TEXT_PATTERN.matcher(line.trim());
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Строка не соответствует текстовому формату лога: " + line);
        }
        String timestamp = matcher.group(1);
        LogLevel level = LogLevel.valueOf(matcher.group(2).trim().toUpperCase());
        String source = matcher.group(3).trim();
        String message = matcher.group(4);
        return new LogEvent(timestamp, level, source, message);
    }
}
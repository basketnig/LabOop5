package logging;

import java.util.Objects;

public class ConsoleLogger implements ILogger {
    private ILogFormatter formatter;

    public ConsoleLogger() {
        this(new TextFormatter());
    }

    public ConsoleLogger(ILogFormatter formatter) {
        this.formatter = Objects.requireNonNullElseGet(formatter, TextFormatter::new);
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        this.formatter = Objects.requireNonNullElseGet(formatter, TextFormatter::new);
    }

    @Override
    public void log(LogEvent event) {
        if (event == null) {
            return;
        }
        System.out.println(formatter.format(event));
    }
}

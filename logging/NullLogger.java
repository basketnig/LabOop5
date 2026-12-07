package logging;

public class NullLogger implements ILogger {
    private ILogFormatter formatter;

    public NullLogger() {
        this.formatter = new TextFormatter();
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        this.formatter = formatter;
    }

    @Override
    public void log(LogEvent event) {
    }
}

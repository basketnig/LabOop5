package logging;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;

public class FileLogger implements ILogger {
    private final Path filePath;
    private final BufferedWriter writer;
    private ILogFormatter formatter;
    private boolean closed = false;

    public FileLogger(String fileName) {
        this(fileName, new TextFormatter());
    }

    public FileLogger(String fileName, ILogFormatter formatter) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("имя файла лога не может быть пустым");
        }
        this.filePath = Path.of(fileName.trim());
        this.formatter = Objects.requireNonNullElseGet(formatter, TextFormatter::new);
        try {
            Path parent = this.filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            this.writer = Files.newBufferedWriter(
                    this.filePath,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new UncheckedIOException("ошибка открытия файла лога: " + this.filePath, e);
        }
    }

    public Path getFilePath() {
        return filePath;
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        this.formatter = Objects.requireNonNullElseGet(formatter, TextFormatter::new);
    }

    @Override
    public void log(LogEvent event) {
        if (event == null || closed) {
            return;
        }
        String formatted = formatter.format(event);
        try {
            writer.write(formatted);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new UncheckedIOException("ошибка записи в файл лога: " + filePath, e);
        }
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            writer.close();
        } catch (IOException e) {
            throw new UncheckedIOException("ошибка закрытия файла лога: " + filePath, e);
        }
    }
}
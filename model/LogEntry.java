package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LogEntry {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public enum LogLevel { DEBUG, INFO, WARNING, ERROR }

    private final LocalDateTime timestamp;
    private final LogLevel level;
    private final String source;
    private final String message;

    public LogEntry(LogLevel level, String source, String message) {
        this.timestamp = LocalDateTime.now();
        this.level = level;
        this.source = source;
        this.message = message;
    }

    public static LogEntry debug(String src, String msg) { return new LogEntry(LogLevel.DEBUG, src, msg); }
    public static LogEntry info(String src, String msg) { return new LogEntry(LogLevel.INFO, src, msg); }
    public static LogEntry warning(String src, String msg) { return new LogEntry(LogLevel.WARNING, src, msg); }
    public static LogEntry error(String src, String msg) { return new LogEntry(LogLevel.ERROR, src, msg); }

    public LocalDateTime getTimestamp() { return timestamp; }
    public String getFormattedTimestamp() { return timestamp.format(FORMATTER); }
    public LogLevel getLevel() { return level; }
    public String getSource() { return source; }
    public String getMessage() { return message; }

    @Override public String toString() {
        return String.format("[%s] [%s] [%s] %s", getFormattedTimestamp(), level.name(), source, message);
    }
}

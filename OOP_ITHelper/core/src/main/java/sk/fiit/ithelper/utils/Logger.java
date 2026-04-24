package sk.fiit.ithelper.utils;

public class Logger {
    public enum LogLevel { DEBUG, INFO, ERROR }

    private static LogLevel currentLevel = LogLevel.DEBUG;

    public static void setLevel(LogLevel level) {
        currentLevel = level;
    }

    public static void debug(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.DEBUG.ordinal()) {
            System.out.println("[DEBUG] " + tag + ": " + message);
        }
    }

    public static void info(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.INFO.ordinal()) {
            System.out.println("[INFO] " + tag + ": " + message);
        }
    }

    public static void error(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.ERROR.ordinal()) {
            System.err.println("[ERROR] " + tag + ": " + message);
        }
    }

    public static void error(String tag, String message, Throwable t) {
        if (currentLevel.ordinal() <= LogLevel.ERROR.ordinal()) {
            System.err.println("[ERROR] " + tag + ": " + message);
            t.printStackTrace(System.err);
        }
    }
}

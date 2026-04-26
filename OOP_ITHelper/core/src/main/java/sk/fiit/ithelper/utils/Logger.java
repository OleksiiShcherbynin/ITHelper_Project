package sk.fiit.ithelper.utils;

/**
 * The type Logger.
 */
public class Logger {
    private Logger() {
    }
    /**
     * The enum Log level.
     */
    public enum LogLevel {
        /**
         * Debug log level.
         */
        DEBUG,
        /**
         * Info log level.
         */
        INFO,
        /**
         * Error log level.
         */
        ERROR }

    private static LogLevel currentLevel = LogLevel.DEBUG;

    /**
     * Sets level.
     *
     * @param level the level
     */
    public static void setLevel(LogLevel level) {
        currentLevel = level;
    }

    /**
     * Debug.
     *
     * @param tag     the tag
     * @param message the message
     */
    public static void debug(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.DEBUG.ordinal()) {
            System.out.println("[DEBUG] " + tag + ": " + message);
        }
    }

    /**
     * Info.
     *
     * @param tag     the tag
     * @param message the message
     */
    public static void info(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.INFO.ordinal()) {
            System.out.println("[INFO] " + tag + ": " + message);
        }
    }

    /**
     * Error.
     *
     * @param tag     the tag
     * @param message the message
     */
    public static void error(String tag, String message) {
        if (currentLevel.ordinal() <= LogLevel.ERROR.ordinal()) {
            System.err.println("[ERROR] " + tag + ": " + message);
        }
    }

    /**
     * Error.
     *
     * @param tag     the tag
     * @param message the message
     * @param t       the t
     */
    public static void error(String tag, String message, Throwable t) {
        if (currentLevel.ordinal() <= LogLevel.ERROR.ordinal()) {
            System.err.println("[ERROR] " + tag + ": " + message);
            t.printStackTrace(System.err);
        }
    }
}

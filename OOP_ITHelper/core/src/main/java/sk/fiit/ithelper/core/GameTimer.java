package sk.fiit.ithelper.core;

/**
 * The type Game timer.
 */
public class GameTimer {

    private float accumulator; // дробные секунды
    private int totalSeconds;
    private boolean running;

    /**
     * Instantiates a new Game timer.
     */
    public GameTimer() {
        accumulator  = 0f;
        totalSeconds = 0;
        running      = true;
    }

    /**
     * Update.
     *
     * @param delta the delta
     */
    public void update(float delta) {
        if (!running) return;
        accumulator += delta;
        // каждый раз когда накопилась ЦЕЛАЯ секунда
        while (accumulator >= 1f) {
            accumulator -= 1f;
            totalSeconds++;
        }
    }

    /**
     * Pause.
     */
    public void pause()  { running = false; }

    /**
     * Resume.
     */
    public void resume() { running = true; }

    /**
     * Reset.
     */
    public void reset() {
        accumulator  = 0f;
        totalSeconds = 0;
    }

    /**
     * Reset.
     *
     * @param startFrom the start from
     */
    public void reset(int startFrom) {
        accumulator  = 0f;
        totalSeconds = startFrom;
    }

    /**
     * Gets total seconds.
     *
     * @return the total seconds
     */
    public int getTotalSeconds() { return totalSeconds; }

    /**
     * Is running boolean.
     *
     * @return the boolean
     */
    public boolean isRunning()   { return running; }

    @Override
    public String toString() {
        int mins = totalSeconds/60;
        int secs = totalSeconds%60;
        return String.format("%02d:%02d", mins, secs); // отладка
    }
}

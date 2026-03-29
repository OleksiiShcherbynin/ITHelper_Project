package sk.fiit.ithelper.core;

public class GameTimer {

    private float accumulator; // дробные секунды
    private int totalSeconds;
    private boolean running;

    public GameTimer() {
        accumulator  = 0f;
        totalSeconds = 0;
        running      = true;
    }

    public void update(float delta) {
        if (!running) return;
        accumulator += delta;
        // каждый раз когда накопилась ЦЕЛАЯ секунда
        while (accumulator >= 1f) {
            accumulator -= 1f;
            totalSeconds++;
        }
    }

    public void pause()  { running = false; }
    public void resume() { running = true; }

    public void reset() {
        accumulator  = 0f;
        totalSeconds = 0;
    }
    public void reset(int startFrom) {
        accumulator  = 0f;
        totalSeconds = startFrom;
    }

    public int getTotalSeconds() { return totalSeconds; }
    public boolean isRunning()   { return running; }

    @Override
    public String toString() {
        int mins = totalSeconds/60;
        int secs = totalSeconds%60;
        return String.format("%02d:%02d", mins, secs); // отладка
    }
}

package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

/**
 * Base abstract class for all tasks in the game.
 */
public abstract class Task {

    /**
     * The Name.
     */
    protected String name;
    /**
     * The Difficulty.
     */
    protected int difficulty;
    /**
     * The Time required.
     */
    protected float timeRequired;
    /**
     * The Progress.
     */
    protected float progress;


    /**
     * Instantiates a new Task.
     *
     * @param name         the name
     * @param difficulty   the difficulty
     * @param timeRequired the time required
     */
    public Task(String name, int difficulty, float timeRequired) {
        this.name = name;
        this.difficulty = difficulty;
        this.timeRequired = timeRequired;
        this.progress = 0f;
    }

    // каждому свой будет

    /**
     * Processes the task progress.
     *
     * @param player the player interacting with the task
     * @param delta  delta time
     */
    public abstract void process(Player player, float delta);

    /**
     * Gets target station name.
     *
     * @return the target station name
     */
    public abstract String getTargetStationName();

    /**
     * Is completed boolean.
     *
     * @return the boolean
     */
    public boolean isCompleted() {
        return progress >= timeRequired;
    }

    /**
     * Reset.
     */
    public void reset() {
        progress = 0f;
    }

    /**
     * Reset.
     *
     * @param newTime the new time
     */
    public void reset(float newTime) {
        this.timeRequired = newTime;
        this.progress = 0f;
    }

    /**
     * Gets name.
     *
     * @return the name
     */
    public String getName()        { return name; }

    /**
     * Gets difficulty.
     *
     * @return the difficulty
     */
    public int getDifficulty()     { return difficulty; }

    /**
     * Gets progress.
     *
     * @return the progress
     */
    public float getProgress()     { return progress; }

    /**
     * Gets time required.
     *
     * @return the time required
     */
    public float getTimeRequired() { return timeRequired; }



    @Override
    public String toString() {
        return name + " [" + (int)progress + "/" + (int)timeRequired + "s]"; // отладка
    }
}

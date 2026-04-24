package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public abstract class Task {

    protected String name;
    protected int difficulty;
    protected float timeRequired;
    protected float progress;


    public Task(String name, int difficulty, float timeRequired) {
        this.name = name;
        this.difficulty = difficulty;
        this.timeRequired = timeRequired;
        this.progress = 0f;
    }

    // каждому свой будет
    public abstract void process(Player player, float delta);

    public abstract String getTargetStationName();

    public boolean isCompleted() {
        return progress >= timeRequired;
    }

    public void reset() {
        progress = 0f;
    }

    public void reset(float newTime) {
        this.timeRequired = newTime;
        this.progress = 0f;
    }

    public String getName()        { return name; }
    public int getDifficulty()     { return difficulty; }
    public float getProgress()     { return progress; }
    public float getTimeRequired() { return timeRequired; }



    @Override
    public String toString() {
        return name + " [" + (int)progress + "/" + (int)timeRequired + "s]"; // отладка
    }
}

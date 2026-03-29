package sk.fiit.ithelper.entity;

import sk.fiit.ithelper.task.Task;

public class Client extends Npc {
    private Task task;
    private boolean served;

    public Client(float x, float y, Task task) {
        super(x, y, "Client");
        this.task = task;
        this.served = false;
    }

    public Task getTask() { return task; }
    public boolean isServed() { return served; }
    public void setServed(boolean served) { this.served = served; }

    @Override
    public void update(float delta) {    }

    @Override
    public String toString() {
        return "Client{task=" + task.getName() + ", served=" + served + "}";
    }
}

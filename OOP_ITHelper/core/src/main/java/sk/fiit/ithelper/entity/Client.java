package sk.fiit.ithelper.entity;

import sk.fiit.ithelper.task.Task;

/**
 * The type Client.
 */
public class Client extends Npc {
    private Task task;
    private boolean served;

    /**
     * Instantiates a new Client.
     *
     * @param x    the x
     * @param y    the y
     * @param task the task
     */
    public Client(float x, float y, Task task) {
        super(x, y, "Client");
        this.task = task;
        this.served = false;
    }

    /**
     * Gets task.
     *
     * @return the task
     */
    public Task getTask() { return task; }

    /**
     * Is served boolean.
     *
     * @return the boolean
     */
    public boolean isServed() { return served; }

    /**
     * Sets served.
     *
     * @param served the served
     */
    public void setServed(boolean served) { this.served = served; }

    @Override
    public void update(float delta) {    }

    @Override
    public String toString() {
        return "Client{task=" + task.getName() + ", served=" + served + "}";
    }
}

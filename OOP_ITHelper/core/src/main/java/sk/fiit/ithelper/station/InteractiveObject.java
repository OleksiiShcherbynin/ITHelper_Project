
package sk.fiit.ithelper.station;

import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.task.Task;

public abstract class InteractiveObject extends RoomObject implements Interactable {

    protected String name;
    protected boolean available;
    protected Task curTask;


    public InteractiveObject(float x , float y, String name) {
        super(x, y);
        this.name = name;
        this.available = true;
    }

    @Override
    public String getName() { return name; }

    @Override
    public boolean isAvailable() { return available; }

    @Override
    public String getInteractionHint() { return available ? "Press E to work" : "Busy";
    }

    // класть таски
    public void assignTask(Task task) {

        this.curTask = task;
        this.available = false;
    }


    public void setAvailable(boolean available) { this.available = available; }
}

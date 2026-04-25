package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

/**
 * The type Hardware task.
 */
public class HardwareTask extends Task {
    /**
     * Instantiates a new Hardware task.
     */
    public HardwareTask() {
        super("Hardware Fix", 1, 10f);
    }

    @Override
    public void process(Player player, float delta) {
        progress += delta;
    }

    @Override
    public String getTargetStationName() {
        return "SparePartsRack";
    }
}

package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

/**
 * The type Server maintenance task.
 */
public class ServerMaintenanceTask extends Task {

    /**
     * Instantiates a new Server maintenance task.
     */
    public ServerMaintenanceTask() {
        super("Server Maintenance", 2, 15f);
    }

    @Override
    public void process(Player player, float delta) {
        progress += delta;
    }

    @Override
    public String getTargetStationName() {
        return "ServerRack";
    }
}

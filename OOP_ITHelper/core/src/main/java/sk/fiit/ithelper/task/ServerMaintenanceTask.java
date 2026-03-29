package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public class ServerMaintenanceTask extends Task {

    public ServerMaintenanceTask() {
        super("Server Maintenance", 2, 15f);
    }

    @Override
    public void process(Player player) {
        //  сделать нормальную механику
        progress += 0.2f;
    }
}

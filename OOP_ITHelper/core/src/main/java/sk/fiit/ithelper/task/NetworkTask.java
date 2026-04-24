package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public class NetworkTask extends Task {
    public NetworkTask() {
        super("Network Fix", 1, 10f);
    }

    @Override
    public void process(Player player, float delta) {
        progress += delta;
    }

    @Override
    public String getTargetStationName() {
        return "WifiStation";
    }
}

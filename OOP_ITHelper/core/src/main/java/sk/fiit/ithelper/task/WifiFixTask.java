package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public class WifiFixTask extends Task {

    public WifiFixTask() {
        super("Wi-Fi Fix", 1, 10f);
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

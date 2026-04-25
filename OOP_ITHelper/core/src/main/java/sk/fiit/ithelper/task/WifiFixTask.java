package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

/**
 * The type Wifi fix task.
 */
public class WifiFixTask extends Task {

    /**
     * Instantiates a new Wifi fix task.
     */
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

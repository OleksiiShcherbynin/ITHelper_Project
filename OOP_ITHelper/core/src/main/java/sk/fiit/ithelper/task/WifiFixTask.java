package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public class WifiFixTask extends Task {

    public WifiFixTask() {
        super("Wi-Fi Fix", 1, 10f);
    }

    @Override
    public void process(Player player) {
        //  сделать нормальную механику
        progress += 0.1f;
    }
}

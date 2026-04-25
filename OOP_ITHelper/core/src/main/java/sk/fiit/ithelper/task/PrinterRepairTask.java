
package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

/**
 * The type Printer repair task.
 */
public class PrinterRepairTask extends Task {

    /**
     * Instantiates a new Printer repair task.
     */
    public PrinterRepairTask() {
        super("Printer Repair", 2, 15f);
    }

    @Override
    public void process(Player player, float delta) {
        progress += delta;
    }

    @Override
    public String getTargetStationName() {
        return "Printer";
    }
}

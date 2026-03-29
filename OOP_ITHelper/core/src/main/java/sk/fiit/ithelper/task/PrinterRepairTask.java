
package sk.fiit.ithelper.task;

import sk.fiit.ithelper.entity.Player;

public class PrinterRepairTask extends Task {

    public PrinterRepairTask() {
        super("Printer Repair", 2, 15f);
    }

    @Override
    public void process(Player player) {
        //  сделать нормальную механику
        progress += 0.1f;
    }
}

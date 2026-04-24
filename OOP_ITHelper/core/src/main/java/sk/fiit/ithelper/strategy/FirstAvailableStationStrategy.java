package sk.fiit.ithelper.strategy;

import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

public class FirstAvailableStationStrategy implements NpcTargetSelectionStrategy {

    @Override
    public InteractiveObject selectStation(List<RoomObject> objects, float[] spawnPoint) {
        if (objects == null || objects.isEmpty()) {
            return null;
        }

        for (RoomObject object : objects) {
            if (object instanceof InteractiveObject station && station.isAvailable() && !station.hasTask()) {
                return station;
            }
        }
        return null;
    }
}

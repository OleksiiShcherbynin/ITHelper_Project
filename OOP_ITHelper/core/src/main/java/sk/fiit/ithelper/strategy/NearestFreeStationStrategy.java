package sk.fiit.ithelper.strategy;

import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

/**
 * The type Nearest free station strategy.
 */
public class NearestFreeStationStrategy implements NpcTargetSelectionStrategy {
    /**
     * Instantiates a new Nearest free station strategy.
     */
    public NearestFreeStationStrategy() {
    }

    @Override
    public InteractiveObject selectStation(List<RoomObject> objects, float[] spawnPoint) {
        if (objects == null || objects.isEmpty() || spawnPoint == null || spawnPoint.length < 2) {
            return null;
        }

        InteractiveObject nearest = null;
        float minDistance = Float.MAX_VALUE;

        float startX = spawnPoint[0];
        float startY = spawnPoint[1];

        for (RoomObject object : objects) {
            if (object instanceof InteractiveObject station && station.isAvailable() && !station.hasTask()) {
                float dx = station.getX() - startX;
                float dy = station.getY() - startY;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);

                if (dist < minDistance) {
                    minDistance = dist;
                    nearest = station;
                }
            }
        }

        return nearest;
    }
}

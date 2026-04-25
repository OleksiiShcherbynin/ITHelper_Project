package sk.fiit.ithelper.strategy;

import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

/**
 * The interface Npc target selection strategy.
 */
public interface NpcTargetSelectionStrategy {
    /**
     * Select station interactive object.
     *
     * @param objects    the objects
     * @param spawnPoint the spawn point
     * @return the interactive object
     */
    InteractiveObject selectStation(List<RoomObject> objects, float[] spawnPoint);
}

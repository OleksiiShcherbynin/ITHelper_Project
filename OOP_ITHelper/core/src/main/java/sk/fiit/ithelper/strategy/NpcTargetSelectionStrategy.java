package sk.fiit.ithelper.strategy;

import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

public interface NpcTargetSelectionStrategy {
    InteractiveObject selectStation(List<RoomObject> objects, float[] spawnPoint);
}

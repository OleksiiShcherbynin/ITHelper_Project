package sk.fiit.ithelper.strategy;

import org.junit.jupiter.api.Test;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class NpcTargetSelectionStrategyTest {

    @Test
    void firstAvailableReturnsFirstFreeStation() {
        NpcTargetSelectionStrategy strategy = new FirstAvailableStationStrategy();

        DummyStation busyStation = new DummyStation(100, 100, "S1");
        busyStation.setAvailable(false);
        DummyStation freeStation = new DummyStation(200, 200, "S2");

        InteractiveObject selected = strategy.selectStation(List.of(busyStation, freeStation), new float[]{0, 0});
        assertEquals(freeStation, selected);
    }

    @Test
    void nearestFreeReturnsClosestStation() {
        NpcTargetSelectionStrategy strategy = new NearestFreeStationStrategy();

        DummyStation farStation = new DummyStation(500, 500, "Far");
        DummyStation nearStation = new DummyStation(100, 100, "Near");

        InteractiveObject selected = strategy.selectStation(List.of(farStation, nearStation), new float[]{0, 0});
        assertEquals(nearStation, selected);
    }

    @Test
    void strategiesReturnNullWhenNoStations() {
        NpcTargetSelectionStrategy first = new FirstAvailableStationStrategy();
        NpcTargetSelectionStrategy nearest = new NearestFreeStationStrategy();

        assertNull(first.selectStation(List.of(), new float[]{0, 0}));
        assertNull(nearest.selectStation(List.of(), new float[]{0, 0}));
    }

    private static class DummyStation extends InteractiveObject {
        public DummyStation(float x, float y, String name) {
            super(x, y, name);
        }

        @Override
        public void update(float delta) {}
    }
}

package sk.fiit.ithelper.core;

import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.NpcState;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.station.InteractiveObject;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.TaskManager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class NpcSpawnSystem {

    private static final float DEFAULT_SPAWN_INTERVAL = 8f;
    private static final int DEFAULT_MAX_ACTIVE_NPCS = 3;
    private static final float DEFAULT_WAIT_TIMEOUT = 2.5f;
    private static final float DEFAULT_NPC_SPEED = 130f;

    private final List<Npc> activeNpcs = new ArrayList<>();
    private final List<float[]> spawnPoints = new ArrayList<>();
    private final float[] exitPoint;

    private final float spawnInterval;
    private final int maxActiveNpcs;
    private final float waitTimeout;
    private final float npcSpeed;

    private float spawnTimer;
    private int nextSpawnPointIndex;

    public NpcSpawnSystem() {
        this(DEFAULT_SPAWN_INTERVAL, DEFAULT_MAX_ACTIVE_NPCS, DEFAULT_WAIT_TIMEOUT, DEFAULT_NPC_SPEED);
    }

    public NpcSpawnSystem(float spawnInterval, int maxActiveNpcs, float waitTimeout, float npcSpeed) {
        this.spawnInterval = (spawnInterval > 0f) ? spawnInterval : DEFAULT_SPAWN_INTERVAL;
        this.maxActiveNpcs = Math.max(1, maxActiveNpcs);
        this.waitTimeout = (waitTimeout > 0f) ? waitTimeout : DEFAULT_WAIT_TIMEOUT;
        this.npcSpeed = (npcSpeed > 0f) ? npcSpeed : DEFAULT_NPC_SPEED;
        this.exitPoint = new float[] { 1640f, 40f };
        spawnPoints.add(new float[] { 40f, 420f });
        spawnPoints.add(new float[] { 40f, 120f });
        spawnPoints.add(new float[] { 120f, 470f });
    }

    public void update(float delta, List<RoomObject> objects, TaskManager taskManager) {
        if (delta <= 0f || taskManager == null) {
            return;
        }

        spawnTimer += delta;
        updateActiveNpcs(delta);

        if (spawnTimer >= spawnInterval) {
            spawnTimer = 0f;
            trySpawnNpc(objects, taskManager);
        }
    }

    private void updateActiveNpcs(float delta) {
        Iterator<Npc> iterator = activeNpcs.iterator();
        while (iterator.hasNext()) {
            Npc npc = iterator.next();
            npc.update(delta);

            if (npc.isDone()) {
                iterator.remove();
                continue;
            }

            if (npc.getState() == NpcState.AT_STATION) {
                handleNpcAtStation(npc);
            }
        }
    }

    private void handleNpcAtStation(Npc npc) {
        InteractiveObject station = npc.getTargetStation();
        if (station == null) {
            return;
        }

        if (!station.hasTask() && npc.getAssignedTask() != null && !npc.isTaskDelivered()) {
            station.assignTask(npc.getAssignedTask());
            npc.markTaskDelivered();
            npc.clearAssignedTask();
            npc.beginLeaving();
            return;
        }

        // station busy - NPC waits a bit in Npc.update() and then leaves on its own
    }

    public boolean trySpawnNpc(List<RoomObject> objects, TaskManager taskManager) {
        if (activeNpcs.size() >= maxActiveNpcs || taskManager == null) {
            return false;
        }

        InteractiveObject station = findFirstFreeStation(objects);
        if (station == null) {
            return false;
        }

        Task task = taskManager.takeNextTask();
        if (task == null) {
            return false;
        }

        float[] spawnPoint = spawnPoints.get(nextSpawnPointIndex);
        nextSpawnPointIndex = (nextSpawnPointIndex + 1) % spawnPoints.size();

        Npc npc = new Npc(spawnPoint[0], spawnPoint[1], "NPC-" + (activeNpcs.size() + 1));
        npc.setSpeed(npcSpeed);
        npc.setWaitTimeout(waitTimeout);
        npc.setTargetStation(station);
        npc.setAssignedTask(task);
        npc.setPaths(createCurvedPath(spawnPoint, station.getX(), station.getY()), createCurvedPath(new float[] { station.getX(), station.getY() }, exitPoint[0], exitPoint[1]));
        activeNpcs.add(npc);
        return true;
    }

    private InteractiveObject findFirstFreeStation(List<RoomObject> objects) {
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

    private float[] createCurvedPath(float[] start, float targetX, float targetY) {
        float midX = (start[0] + targetX) / 2f;
        float midY = (start[1] + targetY) / 2f;
        float curveOffset = 80f;

        return new float[] {
            start[0], start[1],
            midX, midY + curveOffset,
            targetX, targetY
        };
    }

    public List<Npc> getActiveNpcs() {
        return Collections.unmodifiableList(activeNpcs);
    }

    public float getSpawnInterval() {
        return spawnInterval;
    }

    public int getMaxActiveNpcs() {
        return maxActiveNpcs;
    }
}



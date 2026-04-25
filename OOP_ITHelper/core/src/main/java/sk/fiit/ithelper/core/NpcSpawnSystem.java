package sk.fiit.ithelper.core;

import sk.fiit.ithelper.entity.Npc;
import sk.fiit.ithelper.entity.NpcSkin;
import sk.fiit.ithelper.entity.NpcState;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.TaskManager;
import sk.fiit.ithelper.utils.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class NpcSpawnSystem {

    private static final int QUEUE_SIZE = 3;
    private static final float NPC_SPEED = 130f;
    private static final float SPAWN_DELAY = 2.0f;

    public static final float Y_OFFSET = 70f;

    public static final float[][] NPC_WAYPOINTS = {
            { 800f, 180f + Y_OFFSET },
            { 800f, 110f + Y_OFFSET },
            { 840, 120 + Y_OFFSET },
            { 940f, 150f + Y_OFFSET },
            { 980f, 165f + Y_OFFSET }, // 3
            { 1040f, 165f + Y_OFFSET }, // 2
            { 1120f, 165f + Y_OFFSET } // 1
    };

    private static final float[] PATH_TO_EXIT = {
            1040f, 175f + Y_OFFSET,
            980f, 175f + Y_OFFSET,
            940f, 175f + Y_OFFSET,
            840f, 120f + Y_OFFSET,
            800f, 110f + Y_OFFSET,
            800f, 180f + Y_OFFSET
    };

    private final List<Npc> queueNpcs = new ArrayList<>();
    private final List<Npc> leavingNpcs = new ArrayList<>();
    private final TaskManager taskManager;
    private final Random rng = new Random();

    private int npcCounter;
    private float spawnTimer;

    public NpcSpawnSystem(TaskManager taskManager) {
        this.taskManager = taskManager;
        this.npcCounter = 0;
        this.spawnTimer = SPAWN_DELAY;
    }

    public void fillInitialQueue() {
    }

    public void update(float delta) {
        if (queueNpcs.size() < QUEUE_SIZE) {
            spawnTimer += delta;
            if (spawnTimer >= SPAWN_DELAY) {
                spawnNpcToSlot(queueNpcs.size());
                spawnTimer = 0f;
            }
        }

        for (Npc npc : queueNpcs) {
            npc.update(delta);
        }

        Iterator<Npc> it = leavingNpcs.iterator();
        while (it.hasNext()) {
            Npc npc = it.next();
            npc.update(delta);
            if (npc.isDone()) {
                it.remove();
            }
        }
    }

    public Task acceptTaskFromFrontNpc() {
        if (queueNpcs.isEmpty()) {
            return null;
        }

        Npc front = queueNpcs.get(0);
        if (front.getState() != NpcState.WAITING_IN_QUEUE) {
            return null;
        }

        Task task = front.getAssignedTask();
        if (task == null) {
            return null;
        }

        front.clearAssignedTask();

        Logger.info("NpcSpawnSystem", front.getName() + " gave task: " + task.getName());
        return task;
    }

    public void completeFrontNpcDeparture() {
        if (queueNpcs.isEmpty()) {
            return;
        }

        Npc front = queueNpcs.get(0);
        if (front.getState() != NpcState.WAITING_IN_QUEUE) {
            return;
        }

        queueNpcs.remove(0);

        front.markTaskDelivered();
        float[] exitPath = buildExitPath(front.getX(), front.getY());
        front.setPaths(null, exitPath);
        front.beginDepartingHappy();
        leavingNpcs.add(front);

        shiftQueueForward();
    }

    private void shiftQueueForward() {
        for (int i = 0; i < queueNpcs.size(); i++) {
            Npc npc = queueNpcs.get(i);
            int waypointIndex = NPC_WAYPOINTS.length - 1 - i;
            npc.setQueueTarget(NPC_WAYPOINTS[waypointIndex][0], NPC_WAYPOINTS[waypointIndex][1]);
        }
    }

    private void spawnNpcToSlot(int slotIndex) {
        if (slotIndex >= QUEUE_SIZE) {
            return;
        }

        npcCounter++;
        NpcSkin skin = randomSkin();
        Task task = taskManager.takeNextTask();

        float startX = NPC_WAYPOINTS[0][0];
        float startY = NPC_WAYPOINTS[0][1];
        Npc npc = new Npc(startX, startY, "NPC-" + npcCounter, skin);
        npc.setSpeed(NPC_SPEED);
        npc.setAssignedTask(task);

        float[] pathToSlot = buildPathToSlot(slotIndex);
        npc.setPaths(pathToSlot, PATH_TO_EXIT);

        int waypointIndex = NPC_WAYPOINTS.length - 1 - slotIndex;
        npc.setQueueTarget(NPC_WAYPOINTS[waypointIndex][0], NPC_WAYPOINTS[waypointIndex][1]);

        queueNpcs.add(npc);
        Logger.info("NpcSpawnSystem", "Spawned " + npc.getName() + " (" + skin + ") to slot " + slotIndex);
    }

    private float[] buildPathToSlot(int slotIndex) {
        int targetIndex = NPC_WAYPOINTS.length - 1 - slotIndex;
        float[] path = new float[(targetIndex + 1) * 2];
        for (int i = 0; i <= targetIndex; i++) {
            path[i * 2] = NPC_WAYPOINTS[i][0];
            path[i * 2 + 1] = NPC_WAYPOINTS[i][1];
        }
        return path;
    }

    private float[] buildExitPath(float currentX, float currentY) {
        return new float[] {
                currentX, currentY,
                PATH_TO_EXIT[0], PATH_TO_EXIT[1],
                PATH_TO_EXIT[2], PATH_TO_EXIT[3],
                PATH_TO_EXIT[4], PATH_TO_EXIT[5]
        };
    }

    private NpcSkin randomSkin() {
        NpcSkin[] skins = NpcSkin.values();
        return skins[rng.nextInt(skins.length)];
    }

    public List<Npc> getActiveNpcs() {
        List<Npc> all = new ArrayList<>(queueNpcs);
        all.addAll(leavingNpcs);
        return Collections.unmodifiableList(all);
    }

    public List<Npc> getQueueNpcs() {
        return Collections.unmodifiableList(queueNpcs);
    }

    public Npc getFrontNpc() {
        return queueNpcs.isEmpty() ? null : queueNpcs.get(0);
    }
}

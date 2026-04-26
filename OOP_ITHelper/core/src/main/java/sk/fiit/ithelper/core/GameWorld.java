package sk.fiit.ithelper.core;

import com.badlogic.gdx.math.Rectangle;
import sk.fiit.ithelper.entity.Player;
import sk.fiit.ithelper.entity.RoomObject;
import sk.fiit.ithelper.interfaces.Interactable;
import sk.fiit.ithelper.station.*;
import sk.fiit.ithelper.task.Task;
import sk.fiit.ithelper.task.TaskManager;
import sk.fiit.ithelper.utils.EventBus;
import sk.fiit.ithelper.utils.Logger;
import sk.fiit.ithelper.utils.Registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents the main game world containing all logic and objects.
 * Separated from rendering and input systems.
 */
public class GameWorld {

    private static final int SCORE_PER_DIFFICULTY = 100;

    private final GameTimer gameTimer;

    private final Player player;
    private final List<RoomObject> objects; // предметы

    private final List<Rectangle> collisionBlocks;
    private final PlayerMovementSystem movementSystem;
    private final InteractionSystem interactionSystem;
    private final NpcSpawnSystem npcSpawnSystem;
    private final TaskManager taskManager;
    private final Registry<InteractiveObject> stationRegistry;
    private final EventBus eventBus;
    private final LevelManager levelManager;

    private boolean interactionIndicatorVisible;
    private final float[] movementBoundary;
    private Interactable currentInteractable;
    private Interactable activeInteractable;

    private Task activePlayerTask;
    private InteractiveObject activeTaskStation;

    /**
     * Instantiates a new Game world.
     */
    public GameWorld() {
        this(1600f, 533f, new ArrayList<>(), null, new java.util.HashMap<>());
    }

    /**
     * Instantiates a new Game world.
     *
     * @param worldWidth      the world width
     * @param worldHeight     the world height
     * @param collisionBlocks the collision blocks
     */
    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks) {
        this(worldWidth, worldHeight, collisionBlocks, null, new java.util.HashMap<>());
    }

    /**
     * Instantiates a new Game world.
     *
     * @param worldWidth       the world width
     * @param worldHeight      the world height
     * @param collisionBlocks  the collision blocks
     * @param movementBoundary the movement boundary
     */
    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks, float[] movementBoundary) {
        this(worldWidth, worldHeight, collisionBlocks, movementBoundary, new java.util.HashMap<>());
    }

    /**
     * Instantiates a new Game world.
     *
     * @param worldWidth       the world width
     * @param worldHeight      the world height
     * @param collisionBlocks  the collision blocks
     * @param movementBoundary the movement boundary
     * @param interactionZones the interaction zones
     */
    public GameWorld(float worldWidth, float worldHeight, List<Rectangle> collisionBlocks, float[] movementBoundary,
            java.util.Map<String, Rectangle> interactionZones) {
        gameTimer = new GameTimer();
        objects = new ArrayList<>();
        this.collisionBlocks = (collisionBlocks == null) ? new ArrayList<>() : new ArrayList<>(collisionBlocks);
        this.movementSystem = new PlayerMovementSystem();
        this.interactionSystem = new InteractionSystem(25f, interactionZones);
        this.taskManager = new TaskManager();
        this.npcSpawnSystem = new NpcSpawnSystem(taskManager);
        this.stationRegistry = new Registry<>();
        this.eventBus = new EventBus();
        this.levelManager = new LevelManager();
        this.interactionIndicatorVisible = false;
        this.movementBoundary = sanitizeMovementBoundary(movementBoundary, worldWidth, worldHeight);
        this.currentInteractable = null;
        this.activeInteractable = null;
        this.activePlayerTask = null;
        this.activeTaskStation = null;

        // Initialize Observer pattern
        // класс события, на которое мы хотим подписаться
        //
        eventBus.subscribe(InteractiveObject.TaskCompletedEvent.class, event -> {
            InteractiveObject.TaskCompletedEvent e = (InteractiveObject.TaskCompletedEvent) event;
            Logger.info("GameWorld", "Observer: Task " + e.task.getName() + " completed at " + e.station.getName());
        });

        player = createDefaultPlayer();
        initStations();
        npcSpawnSystem.setWorldObjects(objects);
        npcSpawnSystem.fillInitialQueue();
    }

    private Player createDefaultPlayer() {
        return new Player(700, 140);
    }

    private void initStations() {
        registerStation(new Printer(620, 188, 206.333f, 170f));
        registerStation(new ServerRack(425, 160, 170.667f, 250f));
        registerStation(new WifiStation(1383, 72, 240.6667f, 196f));
        registerStation(new SparePartsRack(250, 81, 702.333f, 184.667f));
        registerStation(new ReceptionDesk(1080, 150, 800f, 130f));
    }

    private void registerStation(InteractiveObject station) {
        station.setEventBus(eventBus); //даём возможность станции использовать обзёрвер
        objects.add(station);
        stationRegistry.register(station.getName(), station); // делаем таблицу типа "Printer" => объект Printer
    }

    /**
     * Update.
     *
     * @param delta the delta
     */
    public void update(float delta) {
        update(delta, WorldInputState.none());
    }

    /**
     * Updates the world state based on delta time and input.
     *
     * @param delta      time since last update
     * @param inputState current input state
     */
    // WorldInputState Контейнер для хранения ввода игрока
    public void update(float delta, WorldInputState inputState) {
        gameTimer.update(delta); //обнова таймера
        WorldInputState safeInput = (inputState == null) ? WorldInputState.none() : inputState;// Защита от null

        movementSystem.move(player, delta, safeInput, movementBoundary, collisionBlocks);//движение
        player.update(delta); // для анимации

        objects.forEach(obj -> obj.update(delta));

        currentInteractable = interactionSystem.findNearestInteractable(player, objects); // поиск ближайшего объекта для взаимодействия
        interactionIndicatorVisible = currentInteractable != null;

        updateInteractionState(delta, safeInput.isInteractPressed(), safeInput.isInteractJustPressed()); //обновление логики взаимодействия

        npcSpawnSystem.update(delta);//движение Неписей
    }
    // interactPressed и interactJustPressed получены из WorldInputState
    private void updateInteractionState(float delta, boolean interactPressed, boolean interactJustPressed) {
        if (!isActiveStationStillValid()) { // проверка, не сломалась ли текущая активная станция если отошёл и тд
            stopActiveInteraction();
        }

        if (interactJustPressed && currentInteractable != null) { //если игрок только что нажал кнопку взаимодействия
            if (currentInteractable instanceof ReceptionDesk) { // для рецепшена
                handleReceptionDeskInteraction();
                return;
            }

            if (activeInteractable == currentInteractable) { // если нажали ещё раз
                stopActiveInteraction();
            } else {
                stopActiveInteraction();
                activeInteractable = currentInteractable;
                if (activeInteractable instanceof InteractiveObject station) {
                    station.startInteraction();
                }
            }
        }

        if (!interactPressed || activeInteractable == null) {
            return; // если кнопка не нажата или активного объекта нет, то выходим
        }
        //если активный объект - станция
        if (activeInteractable instanceof InteractiveObject station) {
            if (!station.hasTask()) { // ничего если нет задания
                return;
            }

            Task taskBeforeInteract = station.getCurrentTask();
            station.interact(player, delta * levelManager.getDifficultyMultiplier()); //формула выполнения
            if (!station.hasTask()) {
                activeTaskStation = null;
                stopActiveInteraction();
            }
        } else { // Если активный объект не станция
            activeInteractable.interact(player, delta);
        }
    }

    private void handleReceptionDeskInteraction() {
        if (activePlayerTask != null && activePlayerTask.isCompleted()) { //  у игрока есть задача и она уже завершена
            if (activeTaskStation != null) {
                activeTaskStation.setHighlighted(false); // Снимается подсветка
            }
            awardScoreForCompletedTask(activePlayerTask); // + очки
            activePlayerTask = null;
            activeTaskStation = null;
            npcSpawnSystem.completeFrontNpcDeparture(); //уход
            Logger.info("GameWorld", "Task completed and handed in at ReceptionDesk");
            return;
        }

        if (activePlayerTask != null) { // у игрока уже есть незавершённая задача
            return;
        }

        Task task = npcSpawnSystem.acceptTaskFromFrontNpc(); // игрок берёт новую задачу у NPC
        if (task == null) { // Если задача доступна или нет НПС
            return;
        }

        activePlayerTask = task; // Если задача доступна, она назначается игроку:

        InteractiveObject targetStation = findStationByName(task.getTargetStationName()); // щется нужная станция
        if (targetStation != null) {
            targetStation.assignTask(task); // назначение
            activeTaskStation = targetStation;// сохраняем

            if (levelManager.getCurrentDay() <= 2) { // подсветка
                targetStation.setHighlighted(true);
            }
        }

        Logger.info("GameWorld", "Player accepted task: " + task.getName() + " -> " + task.getTargetStationName());
    }

    private InteractiveObject findStationByName(String stationName) {
        return stationRegistry.get(stationName);
    }

    /**
     * Clears highlights from all stations.
     */
    public void clearAllHighlights() {
        for (RoomObject obj : objects) {
            if (obj instanceof InteractiveObject) {
                ((InteractiveObject) obj).setHighlighted(false);
            }
        }
    }

    private void awardScoreForCompletedTask(Task completedTask) {
        if (completedTask == null) {
            return;
        }
        int points = Math.max(1, completedTask.getDifficulty()) * SCORE_PER_DIFFICULTY; // высчитываем награду от сложности
        levelManager.addScore(points); //+ к прогрессу уровня
        player.addScore(points);// + денежки
    }

    private boolean isActiveStationStillValid() { // метод проверка
        if (activeInteractable == null) { // существует ли объект взаимодействия
            return true;
        }
        if (currentInteractable == null) { // существует ли текущий объект рядом
            return false;
        }
        if (activeInteractable != currentInteractable) { // одинаковы ли они
            return false;
        }
        return interactionSystem.isWithinInteractionZone(player, activeInteractable);
    }

    private void stopActiveInteraction() { //остановить взаимодействие
        if (activeInteractable instanceof InteractiveObject station) {
            station.stopInteraction();
        }
        activeInteractable = null; //активный объект очищается
    }

    private float[] sanitizeMovementBoundary(float[] inputBoundary, float worldWidth, float worldHeight) {
        if (inputBoundary != null && inputBoundary.length == 8 && isFiniteBoundary(inputBoundary)) {
            return inputBoundary;
        } // делаем границы мира

        return new float[] {
                0f, 0f,
                worldWidth, 0f,
                worldWidth, worldHeight,
                0f, worldHeight
        };
    }

    private boolean isFiniteBoundary(float[] boundary) {
        for (float value : boundary) {
            if (!Float.isFinite(value)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Dispose.
     */
    public void dispose() {
        objects.forEach(RoomObject::dispose);
    }

    /**
     * Gets game timer.
     *
     * @return the game timer
     */
    public GameTimer getGameTimer() {
        return gameTimer;
    }

    /**
     * Gets player.
     *
     * @return the player
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets objects.
     *
     * @return the objects
     */
    public List<RoomObject> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    /**
     * Gets player hitbox width.
     *
     * @return the player hitbox width
     */
    public float getPlayerHitboxWidth() {
        return movementSystem.getPlayerHitboxWidth();
    }

    /**
     * Gets player hitbox height.
     *
     * @return the player hitbox height
     */
    public float getPlayerHitboxHeight() {
        return movementSystem.getPlayerHitboxHeight();
    }

    /**
     * Gets interact radius.
     *
     * @return the interact radius
     */
    public float getInteractRadius() {
        return interactionSystem.getInteractRadius();
    }

    /**
     * Is interaction indicator visible boolean.
     *
     * @return the boolean
     */
    public boolean isInteractionIndicatorVisible() {
        return interactionIndicatorVisible;
    }

    /**
     * Is near interactable boolean.
     *
     * @return the boolean
     */
    public boolean isNearInteractable() {
        return currentInteractable != null;
    }

    /**
     * Gets active interactable.
     *
     * @return the active interactable
     */
    public Interactable getActiveInteractable() {
        return activeInteractable;
    }

    /**
     * Gets current interactable.
     *
     * @return the current interactable
     */
    public Interactable getCurrentInteractable() {
        return currentInteractable;
    }

    /**
     * Gets npcs.
     *
     * @return the npcs
     */
    public List<sk.fiit.ithelper.entity.Npc> getNpcs() {
        return npcSpawnSystem.getActiveNpcs();
    }

    /**
     * Gets active player task.
     *
     * @return the active player task
     */
    public Task getActivePlayerTask() {
        return activePlayerTask;
    }

    /**
     * Gets active task station.
     *
     * @return the active task station
     */
    public InteractiveObject getActiveTaskStation() {
        return activeTaskStation;
    }

    /**
     * Gets level manager.
     *
     * @return the level manager
     */
    public LevelManager getLevelManager() {
        return levelManager;
    }
}

package sk.fiit.ithelper.utils;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import sk.fiit.ithelper.exceptions.GameLoadException;

/**
 * The type Save manager.
 */
public class SaveManager {

    private static final String SAVE_FILE = "savegame.json";
    private final Json json;

    /**
     * Instantiates a new Save manager.
     */
    public SaveManager() {
        this.json = new Json();
    }

    /**
     * The type Game state data.
     */
    public static class GameStateData {
        /**
         * Instantiates a new Game state data.
         */
        public GameStateData() {
        }
        /**
         * The Player score.
         */
        public int playerScore;
        /**
         * The Elapsed seconds.
         */
        public int elapsedSeconds;
        /**
         * The Current day.
         */
        public int currentDay;
        /**
         * The Time bonus.
         */
        public float timeBonus;
        /**
         * The Speed bonus.
         */
        public float speedBonus;
    }

    /**
     * Save game.
     *
     * @param score          the score
     * @param elapsedSeconds the elapsed seconds
     * @param day            the day
     * @param timeBonus      the time bonus
     * @param speedBonus     the speed bonus
     */
    public void saveGame(int score, int elapsedSeconds, int day, float timeBonus, float speedBonus) {
        GameStateData data = new GameStateData();
        data.playerScore = score;
        data.elapsedSeconds = elapsedSeconds;
        data.currentDay = day;
        data.timeBonus = timeBonus;
        data.speedBonus = speedBonus;

        String jsonString = json.toJson(data);
        FileHandle file = Gdx.files.local(SAVE_FILE);
        file.writeString(jsonString, false);
        Logger.info("SaveManager", "Game saved successfully.");
    }

    /**
     * Load game game state data.
     *
     * @return the game state data
     */
    public GameStateData loadGame() {
        FileHandle file = Gdx.files.local(SAVE_FILE);
        if (!file.exists()) {
            return null;
        }

        try {
            String jsonString = file.readString();
            GameStateData data = json.fromJson(GameStateData.class, jsonString);
            Logger.info("SaveManager", "Game loaded successfully.");
            return data;
        } catch (Exception e) {
            throw new GameLoadException("Failed to parse save file", e);
        }
    }
}

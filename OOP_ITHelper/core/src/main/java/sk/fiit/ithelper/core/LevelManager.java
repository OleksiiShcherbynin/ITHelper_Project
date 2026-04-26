package sk.fiit.ithelper.core;

import sk.fiit.ithelper.utils.Logger;

/**
 * Manages game levels (days), difficulty scaling, and player upgrades.
 */
public class LevelManager {
    private int currentDay = 1;
    private int dayScore = 0;
    private int totalScore = 0;
    private float totalElapsedTime = 0;
    private boolean infiniteMode = false;

    private float timeBonus = 0;
    private float speedBonus = 0;

    /**
     * Instantiates a new Level manager.
     */
    public LevelManager() {
    }

    /**
     * Add score.
     *
     * @param points the points
     */
    public void addScore(int points) {
        this.dayScore += points;
        this.totalScore += points;
    }

    /**
     * Spend points boolean.
     *
     * @param amount the amount
     * @return the boolean
     */
    public boolean spendPoints(int amount) {
        if (totalScore >= amount) {
            totalScore -= amount;
            Logger.info("LevelManager", "Spent " + amount + " points. Remaining: " + totalScore);
            return true;
        }
        return false;
    }

    /**
     * Apply time upgrade.
     */
    public void applyTimeUpgrade() {
        if (spendPoints(100)) {
            timeBonus += 10f;
            Logger.info("LevelManager", "Time upgrade applied. Total bonus: " + timeBonus + "s");
        }
    }

    /**
     * Apply speed upgrade.
     */
    public void applySpeedUpgrade() {
        if (spendPoints(100)) {
            speedBonus += 0.05f;
            Logger.info("LevelManager", "Speed upgrade applied. Total bonus: +" + (speedBonus * 100) + "%");
        }
    }

    /**
     * Gets points target.
     *
     * @return the points target
     */
    public int getPointsTarget() {
        return switch (currentDay) {
            case 1 -> 600;
            case 2 -> 1200;
            case 3 -> 2000;
            case 4 -> 3000;
            case 5 -> 4500;
            default -> 5000 + (currentDay * 1000);
        };
    }

    /**
     * Gets difficulty multiplier.
     *
     * @return the difficulty multiplier
     */
    public float getDifficultyMultiplier() {
        float baseMultiplier = switch (currentDay) {
            case 1 -> 1.0f;
            case 2 -> 0.80f;
            case 3 -> 0.60f;
            case 4 -> 0.45f;
            case 5 -> 0.35f;
            default -> 0.30f;
        };
        return baseMultiplier * (1.0f + speedBonus);
    }

    /**
     * Gets time bonus.
     *
     * @return the time bonus
     */
    public float getTimeBonus() {
        return timeBonus;
    }

    /**
     * Gets speed bonus.
     *
     * @return the speed bonus
     */
    public float getSpeedBonus() {
        return speedBonus;
    }

    /**
     * Is day complete boolean.
     *
     * @return the boolean
     */
    public boolean isDayComplete() {
        return dayScore >= getPointsTarget();
    }

    /**
     * Next day.
     */
    public void nextDay() {
        currentDay++;
        dayScore = 0;
        Logger.info("LevelManager", "Starting Day " + currentDay);
    }

    /**
     * Gets current day.
     *
     * @return the current day
     */
    public int getCurrentDay() {
        return currentDay;
    }

    /**
     * Gets day score.
     *
     * @return the day score
     */
    public int getDayScore() {
        return dayScore;
    }

    /**
     * Gets total score.
     *
     * @return the total score
     */
    public int getTotalScore() {
        return totalScore;
    }

    /**
     * Sets total score.
     *
     * @param totalScore the total score
     */
    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    /**
     * Sets current day.
     *
     * @param currentDay the current day
     */
    public void setCurrentDay(int currentDay) {
        this.currentDay = currentDay;
    }

    /**
     * Sets upgrades.
     *
     * @param timeBonus  the time bonus
     * @param speedBonus the speed bonus
     */
    public void setUpgrades(float timeBonus, float speedBonus) {
        this.timeBonus = timeBonus;
        this.speedBonus = speedBonus;
    }

    /**
     * Add elapsed time.
     *
     * @param seconds the seconds
     */
    public void addElapsedTime(float seconds) {
        this.totalElapsedTime += seconds;
    }

    /**
     * Gets total elapsed time.
     *
     * @return the total elapsed time
     */
    public float getTotalElapsedTime() {
        return totalElapsedTime;
    }

    /**
     * Is infinite mode boolean.
     *
     * @return the boolean
     */
    public boolean isInfiniteMode() {
        return infiniteMode;
    }

    /**
     * Sets infinite mode.
     *
     * @param infiniteMode the infinite mode
     */
    public void setInfiniteMode(boolean infiniteMode) {
        this.infiniteMode = infiniteMode;
    }
}

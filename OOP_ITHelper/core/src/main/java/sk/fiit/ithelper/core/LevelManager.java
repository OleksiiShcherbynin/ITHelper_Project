package sk.fiit.ithelper.core;

/**
 * Manages game days, point targets, and difficulty scaling.
 */
public class LevelManager {
    private int currentDay = 1;
    private int totalScore = 0;
    private int dayScore = 0;

    /**
     * Gets current day.
     *
     * @return the current day
     */
    public int getCurrentDay() {
        return currentDay;
    }

    /**
     * Sets current day.
     *
     * @param currentDay the current day
     */
    public void setCurrentDay(int currentDay) {
        this.currentDay = Math.max(1, Math.min(5, currentDay));
    }

    /**
     * Gets points target for the current day.
     *
     * @return the points target
     */
    public int getPointsTarget() {
        return switch (currentDay) {
            case 1 -> 500;
            case 2 -> 1000;
            case 3 -> 1500;
            case 4 -> 2200;
            case 5 -> 3000;
            default -> 500;
        };
    }

    /**
     * Gets difficulty multiplier for task progress.
     * Slower progress for higher days.
     *
     * @return the difficulty multiplier
     */
    public float getDifficultyMultiplier() {
        return switch (currentDay) {
            case 1 -> 1.0f;
            case 2 -> 0.85f;
            case 3 -> 0.70f;
            case 4 -> 0.60f;
            case 5 -> 0.50f;
            default -> 1.0f;
        };
    }

    /**
     * Adds score.
     *
     * @param points the points
     */
    public void addScore(int points) {
        this.dayScore += points;
        this.totalScore += points;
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
     * Gets day score.
     *
     * @return the day score
     */
    public int getDayScore() {
        return dayScore;
    }

    /**
     * Reset day score for a new level.
     */
    public void resetDayScore() {
        this.dayScore = 0;
    }

    /**
     * Advance to next day.
     *
     * @return true if advanced, false if already at last day
     */
    public boolean nextDay() {
        if (currentDay < 5) {
            currentDay++;
            resetDayScore();
            return true;
        }
        return false;
    }

    /**
     * Is day complete boolean.
     *
     * @return the boolean
     */
    public boolean isDayComplete() {
        return dayScore >= getPointsTarget();
    }
}

/**
 * Level Manager
 * Manages level progression, score thresholds, and unlocking system
 *
 * @author WorkBuddy AI
 * Copyright (c) 2024
 */
package com.team17.flappycow;

import android.app.Activity;
import android.content.SharedPreferences;

/**
 * Manages the 100-level progression system
 */
public class LevelManager {

    /** Total number of levels */
    public static final int TOTAL_LEVELS = 100;

    /** Base score for level 1 */
    public static final int BASE_SCORE = 10;

    /** Score increment per level (fixed value) */
    public static final int SCORE_INCREMENT = 5;

    /** SharedPreferences key for highest unlocked level */
    public static final String LEVEL_SAVE_NAME = "LEVEL_PROGRESS";

    /** Key for unlocked level */
    public static final String KEY_UNLOCKED_LEVEL = "unlocked_level";

    /** Key prefix for level best scores */
    public static final String KEY_LEVEL_BEST_PREFIX = "level_best_";

    /** Key for infinite mode high score */
    public static final String KEY_INFINITE_HIGH_SCORE = "infinite_high_score";

    private Activity activity;

    public LevelManager(Activity activity) {
        this.activity = activity;
    }

    /**
     * Calculate the target score for a given level
     * Formula: BASE_SCORE + (level - 1) * SCORE_INCREMENT
     *
     * @param level the level number (1-100)
     * @return the target score to pass that level
     */
    public static int getTargetScore(int level) {
        if (level < 1) level = 1;
        if (level > TOTAL_LEVELS) level = TOTAL_LEVELS;
        return BASE_SCORE + (level - 1) * SCORE_INCREMENT;
    }

    /**
     * Get the difficulty description for a level
     */
    public static String getDifficultyDescription(int level) {
        if (level <= 20) {
            return "简单";
        } else if (level <= 40) {
            return "普通";
        } else if (level <= 60) {
            return "困难";
        } else if (level <= 80) {
            return "专家";
        } else {
            return "大师";
        }
    }

    /**
     * Get the highest unlocked level
     */
    public int getUnlockedLevel() {
        SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
        return saves.getInt(KEY_UNLOCKED_LEVEL, 1);
    }

    /**
     * Unlock the next level if current level is completed
     */
    public void unlockNextLevel(int currentLevel) {
        int highestUnlocked = getUnlockedLevel();
        int nextLevel = currentLevel + 1;

        if (nextLevel <= TOTAL_LEVELS && nextLevel > highestUnlocked) {
            SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
            SharedPreferences.Editor editor = saves.edit();
            editor.putInt(KEY_UNLOCKED_LEVEL, nextLevel);
            editor.apply();
        }
    }

    /**
     * Check if a level is unlocked
     */
    public boolean isLevelUnlocked(int level) {
        return level <= getUnlockedLevel();
    }

    /**
     * Save the best score for a level
     */
    public void saveLevelBestScore(int level, int score) {
        SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
        String key = KEY_LEVEL_BEST_PREFIX + level;
        int currentBest = saves.getInt(key, 0);

        if (score > currentBest) {
            SharedPreferences.Editor editor = saves.edit();
            editor.putInt(key, score);
            editor.apply();
        }
    }

    /**
     * Get the best score for a level
     */
    public int getLevelBestScore(int level) {
        SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
        return saves.getInt(KEY_LEVEL_BEST_PREFIX + level, 0);
    }

    /**
     * Save infinite mode high score
     */
    public void saveInfiniteHighScore(int score) {
        SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
        int currentHigh = saves.getInt(KEY_INFINITE_HIGH_SCORE, 0);

        if (score > currentHigh) {
            SharedPreferences.Editor editor = saves.edit();
            editor.putInt(KEY_INFINITE_HIGH_SCORE, score);
            editor.apply();
        }
    }

    /**
     * Get infinite mode high score
     */
    public int getInfiniteHighScore() {
        SharedPreferences saves = activity.getSharedPreferences(LEVEL_SAVE_NAME, 0);
        return saves.getInt(KEY_INFINITE_HIGH_SCORE, 0);
    }

    /**
     * Check if player should advance to next level based on current score
     * @return true if level should advance, false otherwise
     */
    public boolean shouldAdvanceLevel(int currentScore, int currentLevel) {
        return currentScore >= getTargetScore(currentLevel);
    }
}

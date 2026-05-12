/**
 * The Game
 * Supports both Infinite Mode and Level Mode (100 levels)
 *
 * @author Lars Harmsen
 * Copyright (c) <2014> <Lars Harmsen - Quchen>
 * Modified for dual mode system
 */

package com.quchen.flappycow;

import android.content.Intent;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.support.v7.app.AppCompatActivity;
import android.view.WindowManager;
import android.widget.Toast;

public class Game extends AppCompatActivity {

    /** Name of the SharedPreference that saves the coins */
    public static final String coin_save = "coin_save";

    /** Key that saves the coin count */
    public static final String coin_key = "coin_key";

    /** Will play things like mooing */
    public static SoundPool soundPool;

    static {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            soundPool = new SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(audioAttributes)
                    .build();
        } else {
            soundPool = new SoundPool(5, AudioManager.STREAM_MUSIC, 0);
        }
    }

    /**
     * Media player for background music (nyan cat theme)
     */
    public static MediaPlayer musicPlayer = null;

    /**
     * Whether the music should play or not
     */
    public boolean musicShouldPlay = false;

    /** Time interval (ms) you have to press the backbutton twice in to exit */
    private static final long DOUBLE_BACK_TIME = 1000;

    /** Saves the time of the last backbutton press */
    private long backPressed;

    /** To do UI things from different threads */
    public MyHandler handler;

    /** Hold all accomplishments */
    public AccomplishmentBox accomplishmentBox;

    /** The view that handles all kind of stuff */
    public GameView view;

    /** The amount of collected coins */
    int coins;

    /** This will increase the revive price */
    public int numberOfRevive = 1;

    /** The dialog displayed when the game is over */
    GameOverDialog gameOverDialog;

    /** Level Manager for managing level progression */
    public LevelManager levelManager;

    /** Current game mode (INFINITE or LEVEL) */
    public GameMode gameMode = GameMode.INFINITE;

    /** Current level number (for level mode) */
    public int currentLevel = 1;

    /** Target score for current level */
    public int targetScore = 0;

    /** Whether level is completed */
    public boolean levelCompleted = false;

    /** Level complete dialog */
    LevelCompleteDialog levelCompleteDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        // Initialize managers
        accomplishmentBox = new AccomplishmentBox();
        levelManager = new LevelManager(this);

        // Parse game mode from intent
        parseIntent();

        view = new GameView(this);
        gameOverDialog = new GameOverDialog(this);
        levelCompleteDialog = new LevelCompleteDialog(this);
        handler = new MyHandler(this);

        setContentView(view);
        initMusicPlayer();
        loadCoins();
    }

    /**
     * Parse the game mode and level from intent
     */
    private void parseIntent() {
        Intent intent = getIntent();
        String modeStr = intent.getStringExtra("GAME_MODE");

        if (modeStr != null) {
            try {
                gameMode = GameMode.valueOf(modeStr);
            } catch (IllegalArgumentException e) {
                gameMode = GameMode.INFINITE;
            }
        }

        if (gameMode == GameMode.LEVEL) {
            currentLevel = intent.getIntExtra("CURRENT_LEVEL", 1);
            targetScore = LevelManager.getTargetScore(currentLevel);
        }
    }

    /**
     * Returns the current game mode
     */
    public GameMode getGameMode() {
        return gameMode;
    }

    /**
     * Returns the current level number
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * Returns the target score for current level
     */
    public int getTargetScore() {
        return targetScore;
    }

    /**
     * Initializes the player with the nyan cat song
     * and sets the position to 0.
     */
    public void initMusicPlayer() {
        if (musicPlayer == null) {
            musicPlayer = MediaPlayer.create(this, R.raw.nyan_cat_theme);
            musicPlayer.setLooping(true);
            musicPlayer.setVolume(MainActivity.volume, MainActivity.volume);
        }
        musicPlayer.seekTo(0);
    }

    private void loadCoins() {
        SharedPreferences saves = this.getSharedPreferences(coin_save, 0);
        this.coins = saves.getInt(coin_key, 0);
    }

    /**
     * Pauses the view and the music
     */
    @Override
    protected void onPause() {
        view.pause();
        if (musicPlayer != null && musicPlayer.isPlaying()) {
            musicPlayer.pause();
        }
        super.onPause();
    }

    /**
     * Resumes the view (but waits the view waits for a tap)
     * and starts the music if it should be running.
     */
    @Override
    protected void onResume() {
        view.drawOnce();
        if (musicShouldPlay && musicPlayer != null) {
            musicPlayer.start();
        }
        super.onResume();
    }

    /**
     * Prevent accidental exits by requiring a double press.
     */
    @Override
    public void onBackPressed() {
        if (System.currentTimeMillis() - backPressed < DOUBLE_BACK_TIME) {
            super.onBackPressed();
        } else {
            backPressed = System.currentTimeMillis();
            Toast.makeText(this, getResources().getString(R.string.on_back_press), Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Release media resources when activity is destroyed.
     */
    @Override
    protected void onDestroy() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.release();
            musicPlayer = null;
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }
        super.onDestroy();
    }

    /**
     * Sends the handler the command to show the GameOverDialog.
     * Because it needs an UI thread.
     */
    public void gameOver() {
        handler.sendMessage(Message.obtain(handler, MyHandler.GAME_OVER_DIALOG));
    }

    public void increaseCoin() {
        this.coins++;
        if (coins >= 50 && !accomplishmentBox.achievement_50_coins) {
            accomplishmentBox.achievement_50_coins = true;
            handler.sendMessage(Message.obtain(handler, 1, R.string.toast_achievement_50_coins, MyHandler.SHOW_TOAST));
        }
    }

    /**
     * What should happen, when an obstacle is passed?
     * In level mode, check if target score is reached.
     */
    public void increasePoints() {
        accomplishmentBox.points++;

        this.view.getPlayer().upgradeBitmap(accomplishmentBox.points);

        // Check achievements
        if (accomplishmentBox.points >= AccomplishmentBox.BRONZE_POINTS) {
            if (!accomplishmentBox.achievement_bronze) {
                accomplishmentBox.achievement_bronze = true;
                handler.sendMessage(Message.obtain(handler, MyHandler.SHOW_TOAST, R.string.toast_achievement_bronze, MyHandler.SHOW_TOAST));
            }

            if (accomplishmentBox.points >= AccomplishmentBox.SILVER_POINTS) {
                if (!accomplishmentBox.achievement_silver) {
                    accomplishmentBox.achievement_silver = true;
                    handler.sendMessage(Message.obtain(handler, MyHandler.SHOW_TOAST, R.string.toast_achievement_silver, MyHandler.SHOW_TOAST));
                }

                if (accomplishmentBox.points >= AccomplishmentBox.GOLD_POINTS) {
                    if (!accomplishmentBox.achievement_gold) {
                        accomplishmentBox.achievement_gold = true;
                        handler.sendMessage(Message.obtain(handler, MyHandler.SHOW_TOAST, R.string.toast_achievement_gold, MyHandler.SHOW_TOAST));
                    }
                }
            }
        }

        // Check level completion in level mode
        if (gameMode == GameMode.LEVEL && !levelCompleted) {
            if (accomplishmentBox.points >= targetScore) {
                levelCompleted = true;
                handler.sendMessage(Message.obtain(handler, MyHandler.LEVEL_COMPLETE));
            }
        }
    }

    /**
     * Show level complete dialog
     */
    public void showLevelComplete() {
        // Save level progress
        levelManager.saveLevelBestScore(currentLevel, accomplishmentBox.points);
        levelManager.unlockNextLevel(currentLevel);

        // Show dialog
        levelCompleteDialog.init(currentLevel, accomplishmentBox.points, targetScore);
        levelCompleteDialog.show();
    }

    /**
     * Handler for UI operations from different threads
     */
    static class MyHandler extends Handler {
        public static final int GAME_OVER_DIALOG = 0;
        public static final int SHOW_TOAST = 1;
        public static final int LEVEL_COMPLETE = 2;

        private Game game;

        public MyHandler(Game game) {
            this.game = game;
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case GAME_OVER_DIALOG:
                    showGameOverDialog();
                    break;
                case SHOW_TOAST:
                    Toast.makeText(game, msg.arg1, Toast.LENGTH_SHORT).show();
                    break;
                case LEVEL_COMPLETE:
                    game.showLevelComplete();
                    break;
            }
        }

        private void showGameOverDialog() {
            // Save infinite mode high score when game is over
            if (game.gameMode == GameMode.INFINITE) {
                game.levelManager.saveInfiniteHighScore(game.accomplishmentBox.points);
            }
            game.gameOverDialog.init();
            game.gameOverDialog.show();
        }
    }
}

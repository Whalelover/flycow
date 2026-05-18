/**
 * The Game
 * Supports both Infinite Mode and Level Mode (100 levels)
 */

package com.team17.flappycow; // 如果你没做全局替换，请改回 com.Hezi.flappycow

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

    public static final String coin_save = "coin_save";
    public static final String coin_key = "coin_key";

    // 1. 保留静态变量，但删除原来的 static {} 代码块
    public static SoundPool soundPool;
    public static MediaPlayer musicPlayer = null;

    // 2. 新增计数器：记录当前有几个Game页面正在运行，防止重启时旧页面杀死新页面的音效
    private static int activeInstances = 0;

    public boolean musicShouldPlay = false;
    private static final long DOUBLE_BACK_TIME = 1000;
    private long backPressed;
    public MyHandler handler;
    public AccomplishmentBox accomplishmentBox;
    public GameView view;
    int coins;
    public int numberOfRevive = 1;
    GameOverDialog gameOverDialog;
    public LevelManager levelManager;
    public GameMode gameMode = GameMode.INFINITE;
    public int currentLevel = 1;
    public int targetScore = 0;
    public boolean levelCompleted = false;
    LevelCompleteDialog levelCompleteDialog;

    // 3. 将初始化封装成方法
    public static void initSoundPool() {
        if (soundPool == null) {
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
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);

        activeInstances++; // 有新游戏开始了，计数+1
        initSoundPool();   // 确保音效池已初始化

        accomplishmentBox = new AccomplishmentBox();
        levelManager = new LevelManager(this);
        parseIntent();

        view = new GameView(this);
        gameOverDialog = new GameOverDialog(this);
        levelCompleteDialog = new LevelCompleteDialog(this);
        handler = new MyHandler(this);

        setContentView(view);
        initMusicPlayer();
        loadCoins();
    }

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

    public GameMode getGameMode() {
        return gameMode;
    }

    public int getCurrentLevel() {
        return currentLevel;
    }

    public int getTargetScore() {
        return targetScore;
    }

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

    @Override
    protected void onPause() {
        view.pause();
        if (musicPlayer != null && musicPlayer.isPlaying()) {
            musicPlayer.pause();
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        view.drawOnce();
        if (musicShouldPlay && musicPlayer != null) {
            musicPlayer.start();
        }
        super.onResume();
    }

    @Override
    public void onBackPressed() {
        if (System.currentTimeMillis() - backPressed < DOUBLE_BACK_TIME) {
            super.onBackPressed();
        } else {
            backPressed = System.currentTimeMillis();
            Toast.makeText(this, getResources().getString(R.string.on_back_press), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        activeInstances--; // 游戏页面被关闭，计数-1

        // 4. 只有当没有任何 Game 页面存活时，才真正释放音乐资源
        if (activeInstances <= 0) {
            if (musicPlayer != null) {
                musicPlayer.stop();
                musicPlayer.release();
                musicPlayer = null;
            }
            if (soundPool != null) {
                soundPool.release();
                soundPool = null;
            }
            activeInstances = 0; // 保底重置
        }
        super.onDestroy();
    }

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

    public void increasePoints() {
        accomplishmentBox.points++;
        this.view.getPlayer().upgradeBitmap(accomplishmentBox.points);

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

        if (gameMode == GameMode.LEVEL && !levelCompleted) {
            if (accomplishmentBox.points >= targetScore) {
                levelCompleted = true;
                view.pause();
                handler.sendMessage(Message.obtain(handler, MyHandler.LEVEL_COMPLETE));
            }
        }
    }

    public void showLevelComplete() {
        levelManager.saveLevelBestScore(currentLevel, accomplishmentBox.points);
        levelManager.unlockNextLevel(currentLevel);
        levelCompleteDialog.init(currentLevel, accomplishmentBox.points, targetScore);
        levelCompleteDialog.show();
    }

    public static class MyHandler extends Handler {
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
            if (game.gameMode == GameMode.INFINITE) {
                game.levelManager.saveInfiniteHighScore(game.accomplishmentBox.points);
            }
            game.gameOverDialog.init();
            game.gameOverDialog.show();
        }
    }
}
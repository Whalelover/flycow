/**
 * Main Menu Activity
 * New home screen with dual mode selection (Infinite & Level Mode) and Skin Changer
 */
package com.team17.flappycow; // <--- 确认这里是你的新包名

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import android.support.v7.app.AppCompatActivity;

public class MainMenuActivity extends AppCompatActivity {

    private Button btnInfiniteMode;
    private Button btnLevelMode;
    private ImageButton btnSound;
    private ImageView imgMedals;
    private TextView tvHighScore;

    // --- 新增：换肤功能相关组件 ---
    private FrameLayout frameSkinChanger;
    private ImageView ivAccessory;
    private int currentSkinIndex = 0;

    private LevelManager levelManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_main_menu);

        levelManager = new LevelManager(this);

        initViews();
        setupListeners();
        updateUI();
    }

    private void initViews() {
        btnInfiniteMode = findViewById(R.id.btn_infinite_mode);
        btnLevelMode = findViewById(R.id.btn_level_mode);
        btnSound = findViewById(R.id.btn_sound);
        imgMedals = findViewById(R.id.img_medals);
        tvHighScore = findViewById(R.id.tv_infinite_high_score);

        // --- 新增：绑定换肤控件 ---
        frameSkinChanger = findViewById(R.id.frame_skin_changer);
        ivAccessory = findViewById(R.id.iv_accessory);
    }

    private void setupListeners() {

        // ==========================================
        // 核心修复：换皮肤点击逻辑
        // ==========================================
        final SharedPreferences prefs = getSharedPreferences("skin_settings", MODE_PRIVATE);
        currentSkinIndex = prefs.getInt("skin_index", 0);
        updateSkinPreview(); // 初始化展示上次选的皮肤

        // 让换肤框响应点击事件
        frameSkinChanger.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 共有 4 种皮肤状态 (0:默认无, 1:墨镜, 2:礼帽, 3:黑帮帽)
                currentSkinIndex = (currentSkinIndex + 1) % 4;

                // 将选中的皮肤存入手机本地
                SharedPreferences.Editor editor = prefs.edit();
                editor.putInt("skin_index", currentSkinIndex);
                editor.apply();

                // 更新界面的牛牛图标
                updateSkinPreview();
            }
        });
        // ==========================================


        // Infinite Mode - Start Game with INFINITE mode
        btnInfiniteMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainMenuActivity.this, Game.class);
                intent.putExtra("GAME_MODE", GameMode.INFINITE.name());
                startActivity(intent);
            }
        });

        // Level Mode - Open Level Selection
        btnLevelMode.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainMenuActivity.this, LevelSelectActivity.class);
                startActivity(intent);
            }
        });

        // Sound Toggle
        btnSound.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleSound();
            }
        });

        // About Button
        Button btnAbout = findViewById(R.id.btn_about);
        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainMenuActivity.this, About.class));
            }
        });
    }

    // --- 新增：更新换皮肤预览图 ---
    private void updateSkinPreview() {
        if (ivAccessory != null) {
            switch (currentSkinIndex) {
                case 0: ivAccessory.setImageResource(android.R.color.transparent); break;
                case 1: ivAccessory.setImageResource(R.drawable.accessory_sunglasses); break;
                case 2: ivAccessory.setImageResource(R.drawable.accessory_sir); break;
                case 3: ivAccessory.setImageResource(R.drawable.accessory_scumbag); break;
            }
        }
    }

    private void toggleSound() {
        if (MainActivity.volume != 0) {
            MainActivity.volume = 0;
            btnSound.setImageResource(R.drawable.speaker_off);
        } else {
            MainActivity.volume = MainActivity.DEFAULT_VOLUME;
            btnSound.setImageResource(R.drawable.speaker);
        }
    }

    private void updateUI() {
        // Update high score display
        int highScore = levelManager.getInfiniteHighScore();
        tvHighScore.setText(getString(R.string.high_score_format, highScore));

        // Update medals display
        SharedPreferences saves = this.getSharedPreferences(MainActivity.medaille_save, 0);
        int medalLevel = saves.getInt(MainActivity.medaille_key, 0);
        imgMedals.setImageResource(R.drawable.socket);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateUI();
    }
}
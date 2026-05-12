/**
 * Main Menu Activity
 * New home screen with dual mode selection (Infinite & Level Mode)
 *
 * @author WorkBuddy AI
 * Copyright (c) 2024
 */
package com.quchen.flappycow;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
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
    }

    private void setupListeners() {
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

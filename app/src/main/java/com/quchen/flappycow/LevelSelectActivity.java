/**
 * Level Selection Activity
 * Displays 100 levels in a grid, showing lock/unlock status
 *
 * @author WorkBuddy AI
 * Copyright (c) 2024
 */
package com.quchen.flappycow;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.support.v7.app.AppCompatActivity;

public class LevelSelectActivity extends AppCompatActivity {

    private GridLayout gridLevels;
    private LevelManager levelManager;

    // Grid item dimensions
    private static final int ITEM_SIZE = 120;
    private static final int ITEM_MARGIN = 8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_level_select);

        levelManager = new LevelManager(this);

        initViews();
        setupListeners();
        generateLevelGrid();
    }

    private void initViews() {
        gridLevels = findViewById(R.id.grid_levels);
    }

    private void setupListeners() {
        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void generateLevelGrid() {
        int unlockedLevel = levelManager.getUnlockedLevel();

        for (int i = 1; i <= LevelManager.TOTAL_LEVELS; i++) {
            final int level = i;
            boolean isUnlocked = level <= unlockedLevel;

            // Create level button
            TextView levelView = createLevelView(level, isUnlocked, unlockedLevel);

            if (isUnlocked) {
                levelView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startLevel(level);
                    }
                });

                // Long press to see best score
                levelView.setOnLongClickListener(new View.OnLongClickListener() {
                    @Override
                    public boolean onLongClick(View v) {
                        int bestScore = levelManager.getLevelBestScore(level);
                        int targetScore = LevelManager.getTargetScore(level);
                        String difficulty = LevelManager.getDifficultyDescription(level);
                        String info = getString(R.string.level_info_format, level, bestScore, targetScore) +
                                      "\n" + getString(R.string.difficulty_label) + ": " + difficulty;
                        Toast.makeText(LevelSelectActivity.this, info, Toast.LENGTH_SHORT).show();
                        return true;
                    }
                });
            }

            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dpToPx(ITEM_SIZE);
            params.height = dpToPx(ITEM_SIZE);
            params.setMargins(dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN));
            params.rowSpec = GridLayout.spec((i - 1) / 5);
            params.columnSpec = GridLayout.spec((i - 1) % 5);

            gridLevels.addView(levelView, params);
        }
    }

    private TextView createLevelView(int level, boolean isUnlocked, int unlockedLevel) {
        TextView view = new TextView(this);

        if (isUnlocked) {
            view.setText(String.valueOf(level));
            view.setTextColor(Color.WHITE);
            view.setTextSize(24);
            view.setTypeface(Typeface.DEFAULT_BOLD);

            // Background based on achievement
            int bestScore = levelManager.getLevelBestScore(level);
            int targetScore = LevelManager.getTargetScore(level);

            if (bestScore >= targetScore) {
                // Gold - completed
                view.setBackgroundResource(R.drawable.level_completed);
            } else {
                // Blue - unlocked but not completed
                view.setBackgroundResource(R.drawable.level_unlocked);
            }

            // Add star icon if completed
            if (bestScore >= targetScore) {
                view.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, R.drawable.ic_star);
                view.setGravity(Gravity.CENTER);
            }
        } else {
            // Locked level
            view.setText("\uD83D\uDD12"); // Lock emoji
            view.setTextSize(28);
            view.setTextColor(Color.GRAY);
            view.setBackgroundResource(R.drawable.level_locked);
        }

        view.setGravity(Gravity.CENTER);

        return view;
    }

    private void startLevel(int level) {
        Intent intent = new Intent(this, Game.class);
        intent.putExtra("GAME_MODE", GameMode.LEVEL.name());
        intent.putExtra("CURRENT_LEVEL", level);
        startActivity(intent);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }
}

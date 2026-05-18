/**
 * Level Complete Dialog
 * Shown when player completes a level in Level Mode
 *
 * @author WorkBuddy AI
 * Copyright (c) 2024
 */
package com.team17.flappycow;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

public class LevelCompleteDialog extends Dialog {

    private Game game;
    private int currentLevel;
    private int yourScore;
    private int targetScore;

    public LevelCompleteDialog(Game game) {
        super(game);
        this.game = game;
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_level_complete);
        setCancelable(false);

        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
    }

    public void init(int level, int score, int target) {
        this.currentLevel = level;
        this.yourScore = score;
        this.targetScore = target;

        // Set texts
        TextView tvLevel = findViewById(R.id.tv_level_number);
        tvLevel.setText(game.getString(R.string.level_number_format, level));

        TextView tvYourScore = findViewById(R.id.tv_your_score);
        tvYourScore.setText(String.valueOf(yourScore));

        TextView tvTargetScore = findViewById(R.id.tv_target_score);
        tvTargetScore.setText(String.valueOf(targetScore));

        // Setup buttons
        Button btnHome = findViewById(R.id.btn_home);
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
                returnToHome();
            }
        });

        Button btnNextLevel = findViewById(R.id.btn_next_level);

        // Check if this is the last level
        if (currentLevel >= LevelManager.TOTAL_LEVELS) {
            btnNextLevel.setText(game.getString(R.string.all_levels_complete));
            btnNextLevel.setEnabled(false);
        } else {
            btnNextLevel.setText(game.getString(R.string.next_level));
            btnNextLevel.setEnabled(true);
            btnNextLevel.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    dismiss();
                    goToNextLevel();
                }
            });
        }
    }

    private void returnToHome() {
        game.finish();
        Intent intent = new Intent(game, MainMenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        game.startActivity(intent);
    }

    private void goToNextLevel() {
        game.finish();
        Intent intent = new Intent(game, Game.class);
        intent.putExtra("GAME_MODE", GameMode.LEVEL.name());
        intent.putExtra("CURRENT_LEVEL", currentLevel + 1);
        game.startActivity(intent);
    }
}

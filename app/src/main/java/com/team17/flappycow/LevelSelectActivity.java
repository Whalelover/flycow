/**
 * Level Selection Activity
 * Displays levels in a grid and refreshes status when returning from game.
 */
package com.team17.flappycow; // <--- 确认包名已更新

import android.content.Intent;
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
    private TextView tvPageInfo;
    private TextView tvPageNumber;
    private Button btnPrevPage;
    private Button btnNextPage;

    private static final int ITEM_SIZE = 60;
    private static final int ITEM_MARGIN = 4;
    private static final int LEVELS_PER_PAGE = 25;
    private static final int TOTAL_LEVELS = LevelManager.TOTAL_LEVELS;
    private static final int TOTAL_PAGES = (TOTAL_LEVELS + LEVELS_PER_PAGE - 1) / LEVELS_PER_PAGE;

    private int currentPage = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        setContentView(R.layout.activity_level_select);

        levelManager = new LevelManager(this);

        initViews();
        setupListeners();

        // 初始加载
        refreshUI();
    }

    /**
     * 核心修复：重写 onResume 方法
     * 当你从 Game 页面过关返回时，系统会调用此方法
     */
    @Override
    protected void onResume() {
        super.onResume();
        // 每次页面重新可见时，都重新读取 SharedPreferences 并刷新网关卡状态
        refreshUI();
    }

    private void refreshUI() {
        generateLevelGrid();
        updatePageUI();
    }

    private void initViews() {
        gridLevels = findViewById(R.id.grid_levels);
        tvPageInfo = findViewById(R.id.tv_page_info);
        tvPageNumber = findViewById(R.id.tv_page_number);
        btnPrevPage = findViewById(R.id.btn_prev_page);
        btnNextPage = findViewById(R.id.btn_next_page);
    }

    private void setupListeners() {
        Button btnBack = findViewById(R.id.btn_back);
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnPrevPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentPage > 1) {
                    currentPage--;
                    refreshUI();
                }
            }
        });

        btnNextPage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentPage < TOTAL_PAGES) {
                    currentPage++;
                    refreshUI();
                }
            }
        });
    }

    private void updatePageUI() {
        int startLevel = (currentPage - 1) * LEVELS_PER_PAGE + 1;
        int endLevel = Math.min(currentPage * LEVELS_PER_PAGE, TOTAL_LEVELS);

        tvPageInfo.setText(getString(R.string.levels_range_format, startLevel, endLevel));
        tvPageNumber.setText(getString(R.string.page_format, currentPage, TOTAL_PAGES));

        btnPrevPage.setEnabled(currentPage > 1);
        btnPrevPage.setAlpha(currentPage > 1 ? 1.0f : 0.5f);
        btnNextPage.setEnabled(currentPage < TOTAL_PAGES);
        btnNextPage.setAlpha(currentPage < TOTAL_PAGES ? 1.0f : 0.5f);
    }

    private void generateLevelGrid() {
        gridLevels.removeAllViews();
        int unlockedLevel = levelManager.getUnlockedLevel();

        int startLevel = (currentPage - 1) * LEVELS_PER_PAGE + 1;
        int endLevel = Math.min(currentPage * LEVELS_PER_PAGE, TOTAL_LEVELS);

        for (int i = startLevel; i <= endLevel; i++) {
            final int level = i;
            boolean isUnlocked = level <= unlockedLevel;

            TextView levelView = createLevelView(level, isUnlocked);

            if (isUnlocked) {
                levelView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        startLevel(level);
                    }
                });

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

            int positionInPage = i - startLevel;
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = dpToPx(ITEM_SIZE);
            params.height = dpToPx(ITEM_SIZE);
            params.setMargins(dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN), dpToPx(ITEM_MARGIN));
            params.rowSpec = GridLayout.spec(positionInPage / 5);
            params.columnSpec = GridLayout.spec(positionInPage % 5);

            gridLevels.addView(levelView, params);
        }
    }

    private TextView createLevelView(int level, boolean isUnlocked) {
        TextView view = new TextView(this);
        if (isUnlocked) {
            view.setText(String.valueOf(level));
            view.setTextColor(Color.WHITE);
            view.setTextSize(16);
            view.setTypeface(Typeface.DEFAULT_BOLD);

            int bestScore = levelManager.getLevelBestScore(level);
            int targetScore = LevelManager.getTargetScore(level);

            if (bestScore >= targetScore) {
                view.setBackgroundResource(R.drawable.level_completed);
            } else {
                view.setBackgroundResource(R.drawable.level_unlocked);
            }
        } else {
            view.setText("\uD83D\uDD12");
            view.setTextSize(18);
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
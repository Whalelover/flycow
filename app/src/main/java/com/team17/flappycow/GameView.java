/**
 * GameView
 * Probably the most important class for the game
 * * @author Hezi
 * Copyright (c) <2014> <Hezi - Hezi>
 */

package com.team17.flappycow; // <--- 恢复为你原本的包名

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.CopyOnWriteArrayList; // 引入线程安全集合

import com.team17.flappycow.Game.MyHandler;
import com.team17.flappycow.sprites.Background;
import com.team17.flappycow.sprites.Coin;
import com.team17.flappycow.sprites.Cow;
import com.team17.flappycow.sprites.Frontground;
import com.team17.flappycow.sprites.NyanCat;
import com.team17.flappycow.sprites.Obstacle;
import com.team17.flappycow.sprites.PauseButton;
import com.team17.flappycow.sprites.PlayableCharacter;
import com.team17.flappycow.sprites.PowerUp;
import com.team17.flappycow.sprites.Toast;
import com.team17.flappycow.sprites.Tutorial;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Build;
import android.os.Message;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class GameView extends SurfaceView{

    /** Milliseconds for game timer tick */
    public static final long UPDATE_INTERVAL = 50;        // = 20 FPS

    private Timer timer = new Timer();
    private TimerTask timerTask;

    /** The surfaceholder needed for the canvas drawing */
    private SurfaceHolder holder;

    private Game game;
    private PlayableCharacter player;
    private Background background;
    private Frontground frontground;

    // 修复：使用 CopyOnWriteArrayList 防止多线程并发修改导致闪退
    private CopyOnWriteArrayList<Obstacle> obstacles = new CopyOnWriteArrayList<Obstacle>();
    private CopyOnWriteArrayList<PowerUp> powerUps = new CopyOnWriteArrayList<PowerUp>();

    private PauseButton pauseButton;
    volatile private boolean paused = true;

    private Tutorial tutorial;
    private boolean tutorialIsShown = true;

    public GameView(Context context) {
        super(context);
        this.game = (Game) context;
        setFocusable(true);

        holder = getHolder();
        player = new Cow(this, game);
        background = new Background(this, game);
        frontground = new Frontground(this, game);
        pauseButton = new PauseButton(this, game);
        tutorial = new Tutorial(this, game);
    }

    private void startTimer() {
        setUpTimerTask();
        timer = new Timer();
        timer.schedule(timerTask, UPDATE_INTERVAL, UPDATE_INTERVAL);
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
            timer.purge();
        }
        if (timerTask != null) {
            timerTask.cancel();
        }
    }

    private void setUpTimerTask() {
        stopTimer();
        timerTask = new TimerTask() {
            @Override
            public void run() {
                GameView.this.run();
            }
        };
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        performClick();
        if(event.getAction() == MotionEvent.ACTION_DOWN
                && !this.player.isDead()){
            if(tutorialIsShown){
                tutorialIsShown = false;
                resume();
                this.player.onTap();
            }else if(paused){
                resume();
            }else if(pauseButton.isTouching((int) event.getX(), (int) event.getY()) && !this.paused){
                pause();
            }else{
                this.player.onTap();
            }
        }
        return true;
    }

    public void run() {
        checkPasses();
        checkOutOfRange();
        checkCollision();
        createObstacle();
        move();

        draw();
    }

    private Canvas getCanvas() {
        Canvas canvas;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            canvas = holder.lockHardwareCanvas();
        } else {
            canvas = holder.lockCanvas();
        }
        return canvas;
    }

    public void showTutorial(){
        player.move();
        pauseButton.move();

        while(!holder.getSurface().isValid()){
            try { Thread.sleep(10); } catch (InterruptedException e) { e.printStackTrace(); }
        }

        Canvas canvas = null;
        try {
            canvas = getCanvas();
            if (canvas != null) {
                drawCanvas(canvas, true);
                tutorial.move();
                tutorial.draw(canvas);
            }
        } finally {
            if (canvas != null) {
                holder.unlockCanvasAndPost(canvas);
            }
        }
    }

    public void pause(){
        stopTimer();
        paused = true;
    }

    public void drawOnce(){
        (new Thread(new Runnable() {
            @Override
            public void run() {
                if(tutorialIsShown){
                    showTutorial();
                } else {
                    draw();
                }
            }
        })).start();
    }

    public void resume(){
        paused = false;
        startTimer();
    }

    private void draw() {
        while(!holder.getSurface().isValid()){
            try { Thread.sleep(10); } catch (InterruptedException e) { e.printStackTrace(); }
        }

        Canvas canvas = null;
        try {
            canvas = getCanvas();
            if (canvas != null) {
                drawCanvas(canvas, true);
            }
        } finally {
            // 修复：确保 Canvas 判空，防止锁屏或切后台导致空指针闪退
            if (canvas != null) {
                holder.unlockCanvasAndPost(canvas);
            }
        }
    }

    private void drawCanvas(Canvas canvas, boolean drawPlayer){
        background.draw(canvas);
        for(Obstacle r : obstacles){
            r.draw(canvas);
        }
        for(PowerUp p : powerUps){
            p.draw(canvas);
        }
        if(drawPlayer){
            player.draw(canvas);
        }
        frontground.draw(canvas);
        pauseButton.draw(canvas);

        drawHUD(canvas);
    }

    private void drawHUD(Canvas canvas) {
        Paint paint = new Paint();
        int textSize = getScoreTextMetrics();

        if (game.getGameMode() == GameMode.LEVEL) {
            String levelText = game.getResources().getString(R.string.level_indicator) + " " + game.getCurrentLevel();
            String scoreText = game.accomplishmentBox.points + " / " + game.getTargetScore();

            paint.setColor(Color.WHITE);
            paint.setTextSize(textSize);
            paint.setShadowLayer(3, 1, 1, Color.BLACK);
            canvas.drawText(levelText, 10, textSize + 10, paint);

            paint.setTextSize(textSize * 2);
            paint.setColor(Color.YELLOW);
            canvas.drawText(scoreText, getWidth() / 2f - paint.measureText(scoreText) / 2, textSize * 2 + 10, paint);

            int barWidth = getWidth() - 40;
            int barHeight = 15;
            int barX = 20;
            int barY = textSize * 2 + 40;

            paint.setColor(Color.DKGRAY);
            paint.setAlpha(150);
            canvas.drawRect(barX, barY, barX + barWidth, barY + barHeight, paint);

            float progress = Math.min((float) game.accomplishmentBox.points / game.getTargetScore(), 1.0f);
            paint.setColor(Color.GREEN);
            paint.setAlpha(255);
            canvas.drawRect(barX, barY, barX + (int) (barWidth * progress), barY + barHeight, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(textSize);
            paint.setShadowLayer(2, 1, 1, Color.BLACK);
            canvas.drawText(game.getResources().getString(R.string.onscreen_coin_text) + " " + game.coins,
                    getWidth() - paint.measureText(game.getResources().getString(R.string.onscreen_coin_text) + " " + game.coins) - 10,
                    getHeight() - 20, paint);

        } else {
            paint.setColor(Color.WHITE);
            paint.setTextSize(textSize);
            paint.setShadowLayer(3, 1, 1, Color.BLACK);
            canvas.drawText(game.getResources().getString(R.string.onscreen_score_text) + " " + game.accomplishmentBox.points
                            + "   " + game.getResources().getString(R.string.onscreen_coin_text) + " " + game.coins,
                    10, textSize + 10, paint);
        }
    }

    private void playerDeadFall(){
        player.dead();
        do{
            player.move();
            draw();
            try { Thread.sleep(UPDATE_INTERVAL/4); } catch (InterruptedException e) { e.printStackTrace(); }
        }while(!player.isTouchingGround());
    }

    private void checkPasses(){
        for(Obstacle o : obstacles){
            if(o.isPassed()){
                if(!o.isAlreadyPassed){
                    o.onPass();
                    createPowerUp();
                }
            }
        }
    }

    private void createPowerUp(){
        if(game.accomplishmentBox.points >= Toast.POINTS_TO_TOAST && !(player instanceof NyanCat)){
            if(game.accomplishmentBox.points == Toast.POINTS_TO_TOAST){
                powerUps.add(new Toast(this, game));
            } else if(Math.random()*100 < 33){
                powerUps.add(new Toast(this, game));
            }
        }

        if((powerUps.size() < 1) && (Math.random()*100 < 20)){
            powerUps.add(new Coin(this, game));
        }
    }

    private void checkOutOfRange(){
        for(int i=0; i<obstacles.size(); i++){
            if(this.obstacles.get(i).isOutOfRange()){
                this.obstacles.remove(i);
                i--;
            }
        }
        for(int i=0; i<powerUps.size(); i++){
            if(this.powerUps.get(i).isOutOfRange()){
                this.powerUps.remove(i);
                i--;
            }
        }
    }

    private void checkCollision(){
        for(Obstacle o : obstacles){
            if(o.isColliding(player)){
                o.onCollision();
                gameOver();
            }
        }
        for(int i=0; i<powerUps.size(); i++){
            if(this.powerUps.get(i).isColliding(player)){
                this.powerUps.get(i).onCollision();
                this.powerUps.remove(i);
                i--;
            }
        }
        if(player.isTouchingEdge()){
            gameOver();
        }
    }

    private void createObstacle(){
        if(obstacles.size() < 1){
            obstacles.add(new Obstacle(this, game));
        }
    }

    private void move(){
        for(Obstacle o : obstacles){
            o.setSpeedX(-getSpeedX());
            o.move();
        }
        for(PowerUp p : powerUps){
            p.move();
        }
        background.setSpeedX(-getSpeedX()/2);
        background.move();
        frontground.setSpeedX(-getSpeedX()*4/3);
        frontground.move();
        pauseButton.move();
        player.move();
    }

    public void changeToNyanCat(){
        game.accomplishmentBox.achievement_toastification = true;
        game.handler.sendMessage(Message.obtain(game.handler,1,R.string.toast_achievement_toastification, MyHandler.SHOW_TOAST));

        PlayableCharacter tmp = this.player;
        this.player = new NyanCat(this, game);
        this.player.setX(tmp.getX());
        this.player.setY(tmp.getY());
        this.player.setSpeedX(tmp.getSpeedX());
        this.player.setSpeedY(tmp.getSpeedY());

        game.musicShouldPlay = true;
        if (Game.musicPlayer != null) {
            Game.musicPlayer.start();
        }
    }

    public int getSpeedX(){
        int speedDefault = this.getWidth() / 45;
        int speedIncrease = (int) (this.getWidth() / 600f * (game.accomplishmentBox.points / 4));
        int speed = speedDefault + speedIncrease;
        return Math.min(speed, 2*speedDefault);
    }

    public void gameOver(){
        pause();
        playerDeadFall();
        game.gameOver();
    }

    public void revive() {
        game.numberOfRevive++;
        new Thread(new Runnable() {
            @Override
            public void run() {
                setupRevive();
            }
        }).start();
    }

    private void setupRevive(){
        game.gameOverDialog.hide();
        player.setY(this.getHeight()/2 - player.getWidth()/2);
        player.setX(this.getWidth()/6);
        obstacles.clear();
        powerUps.clear();
        player.revive();
        for(int i = 0; i < 6; ++i){
            while(!holder.getSurface().isValid()){/*wait*/}
            Canvas canvas = null;
            try {
                canvas = getCanvas();
                if (canvas != null) {
                    drawCanvas(canvas, i%2 == 0);
                }
            } finally {
                if (canvas != null) {
                    holder.unlockCanvasAndPost(canvas);
                }
            }
            try { Thread.sleep(UPDATE_INTERVAL*6); } catch (InterruptedException e) { e.printStackTrace(); }
        }
        resume();
    }

    public int getScoreTextMetrics(){
        return (int) (this.getHeight() / 21.0f);
    }

    public PlayableCharacter getPlayer(){
        return this.player;
    }

    public Game getGame(){
        return this.game;
    }
}
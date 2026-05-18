/**
 * The cow that is controlled by the player
 */

package com.team17.flappycow.sprites; // <--- 精灵类的包名

import com.team17.flappycow.Game;         // <--- 引入新的主包类
import com.team17.flappycow.GameView;
import com.team17.flappycow.MainActivity;
import com.team17.flappycow.R;
import com.team17.flappycow.Util;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;

public class Cow extends PlayableCharacter {

    private static final int POINTS_TO_SIR = 23;
    private static final int POINTS_TO_COOL = 35;

    /** Static bitmap to reduce memory usage. */
    public static Bitmap globalBitmap;

    /** The moo sound */
    private static int sound = -1;

    /** sunglasses, hats and stuff */
    private Accessory accessory;

    public Cow(GameView view, Game game) {
        super(view, game);
        if(globalBitmap == null){
            globalBitmap = Util.getScaledBitmapAlpha8(game, R.drawable.cow);
        }
        this.bitmap = globalBitmap;
        this.width = this.bitmap.getWidth()/(colNr = 8);    // The image has 8 frames in a row
        this.height = this.bitmap.getHeight()/4;            // and 4 in a column
        this.frameTime = 3;        // the frame will change every 3 runs
        this.y = game.getResources().getDisplayMetrics().heightPixels / 2;    // Startposition in in the middle of the screen

        if(sound == -1){
            sound = Game.soundPool.load(game, R.raw.cow, 1);
        }

        this.accessory = new Accessory(view, game);

        // --- 读取主菜单选择的皮肤并应用 ---
        applySkin();
    }

    // 将装配皮肤抽离成独立方法
    private void applySkin() {
        SharedPreferences prefs = game.getSharedPreferences("skin_settings", Context.MODE_PRIVATE);
        int skinIndex = prefs.getInt("skin_index", 0);
        switch (skinIndex) {
            case 1:
                this.accessory.setBitmap(Util.getScaledBitmapAlpha8(game, R.drawable.accessory_sunglasses));
                break;
            case 2:
                this.accessory.setBitmap(Util.getScaledBitmapAlpha8(game, R.drawable.accessory_sir));
                break;
            case 3:
                this.accessory.setBitmap(Util.getScaledBitmapAlpha8(game, R.drawable.accessory_scumbag));
                break;
            default:
                // 如果是0，这里不需要设置配件，默认隐形
                break;
        }
    }

    private void playSound(){
        Game.soundPool.play(sound, MainActivity.volume, MainActivity.volume, 0, 0, 1);
    }

    @Override
    public void onTap(){
        super.onTap();
        playSound();
    }

    /**
     * Calls super.move
     * and manages the frames. (flattering cape)
     */
    @Override
    public void move(){
        changeToNextFrame();
        super.move();

        // manage frames
        if(row != 3){
            // not dead
            if(speedY > getTabSpeed() / 3 && speedY < getMaxSpeed() * 1/3){
                row = 0;
            }else if(speedY > 0){
                row = 1;
            }else{
                row = 2;
            }
        }

        if(this.accessory != null){
            this.accessory.moveTo(this.x, this.y);
        }
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if(this.accessory != null && !isDead){
            this.accessory.draw(canvas);
        }
    }

    /**
     * Calls super.dead
     * And changes the frame to a dead cow -.-
     */
    @Override
    public void dead() {
        this.row = 3;
        this.frameTime = 3;
        super.dead();
    }

    @Override
    public void revive() {
        super.revive();
        // 复活时，重新穿回用户在菜单选择的皮肤
        applySkin();
    }

    @Override
    public void upgradeBitmap(int points) {
        super.upgradeBitmap(points);
        // 游戏进行中自动根据分数获得皮肤的彩蛋保留
        if(points == POINTS_TO_SIR){
            this.accessory.setBitmap(Util.getScaledBitmapAlpha8(game, R.drawable.accessory_sir));
        }else if(points == POINTS_TO_COOL){
            this.accessory.setBitmap(Util.getScaledBitmapAlpha8(game, R.drawable.accessory_sunglasses));
        }
    }
}
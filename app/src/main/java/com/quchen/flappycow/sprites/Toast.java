/**
 * A yummy toast
 * 
 * @author Hezi
 * Copyright (c) <2014> <Hezi - Hezi>
 */

package com.Hezi.flappycow.sprites;

import com.Hezi.flappycow.Game;
import com.Hezi.flappycow.GameView;
import com.Hezi.flappycow.R;
import com.Hezi.flappycow.Util;

import android.graphics.Bitmap;

public class Toast extends PowerUp {
    
    /**
     * Static bitmap to reduce memory usage.
     */
    public static Bitmap globalBitmap;
    
    public static final int POINTS_TO_TOAST = 42;

    public Toast(GameView view, Game game) {
        super(view, game);
        if(globalBitmap == null){
            globalBitmap = Util.getScaledBitmapAlpha8(game, R.drawable.toast);
        }
        this.bitmap = globalBitmap;
        this.width = this.bitmap.getWidth();
        this.height = this.bitmap.getHeight();
    }

    /**
     * When eaten the player will turn into nyan cat.
     */
    @Override
    public void onCollision() {
        super.onCollision();
        view.changeToNyanCat();
    }
    
    
}

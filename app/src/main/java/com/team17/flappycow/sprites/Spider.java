/**
 * A spider with web
 * 
 * BTW Spiders have 8 eyes.
 * 
 * @author Hezi
 * Copyright (c) <2014> <Hezi - Hezi>
 */
package com.team17.flappycow.sprites;

import com.team17.flappycow.Game;
import com.team17.flappycow.GameView;
import com.team17.flappycow.R;
import com.team17.flappycow.Util;

import android.graphics.Bitmap;

public class Spider extends Sprite {
    
    /**
     * Static bitmap to reduce memory usage.
     */
    public static Bitmap globalBitmap;

    public Spider(GameView view, Game game) {
        super(view, game);
        if(globalBitmap == null){
            globalBitmap = Util.getScaledBitmapAlpha8(game, R.drawable.spider_full);
        }
        this.bitmap = globalBitmap;
        this.width = this.bitmap.getWidth();
        this.height = this.bitmap.getHeight();
    }
    
    /**
     * Sets the position
     * @param x
     * @param y
     */
    public void init(int x, int y){
        this.x = x;
        this.y = y;
    }

}

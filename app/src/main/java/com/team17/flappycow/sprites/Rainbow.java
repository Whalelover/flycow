/**
 * Rainbow tail for the nyan cat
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

public class Rainbow extends Sprite {
    
    /**
     * Static bitmap to reduce memory usage.
     */
    public static Bitmap globalBitmap;
    
    public Rainbow(GameView view, Game game) {
        super(view, game);
        if(globalBitmap == null){
            globalBitmap = Util.getScaledBitmapAlpha8(game, R.drawable.rainbow);
        }
        this.bitmap = globalBitmap;
        this.width = this.bitmap.getWidth()/(colNr = 4);
        this.height = this.bitmap.getHeight()/3;
    }

    @Override
    public void move() {
        changeToNextFrame();
        super.move();
    }
    
    
}

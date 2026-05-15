/**
 * The pauseButton
 * 
 * @author Hezi
 * Copyright (c) <2014> <Hezi - Hezi>
 */

package com.Hezi.flappycow.sprites;

import com.Hezi.flappycow.Game;
import com.Hezi.flappycow.GameView;
import com.Hezi.flappycow.R;
import com.Hezi.flappycow.Util;

public class PauseButton extends Sprite{
    public PauseButton(GameView view, Game game) {
        super(view, game);
        this.bitmap = Util.getScaledBitmapAlpha8(game, R.drawable.pause_button);
        this.width = this.bitmap.getWidth();
        this.height = this.bitmap.getHeight();
    }
    
    /**
     * Sets the button in the right upper corner.
     */
    @Override
    public void move(){
        this.x = this.view.getWidth() - this.width;
        this.y = 0;
    }
}
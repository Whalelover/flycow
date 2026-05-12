/**
 * Main Activity / Splashscreen with buttons.
 * Now redirects to MainMenuActivity
 *
 * @author Lars Harmsen
 * Copyright (c) <2014> <Lars Harmsen - Quchen>
 */

package com.quchen.flappycow;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    public static final float DEFAULT_VOLUME = 0.3f;

    /** Volume for sound and music */
    public static float volume = DEFAULT_VOLUME;

    /** Name of the SharedPreference that saves the medals */
    public static final String medaille_save = "medaille_save";

    /** Key that saves the medal */
    public static final String medaille_key = "medaille_key";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Redirect to MainMenuActivity
        Intent intent = new Intent(this, MainMenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    public void muteToggle() {
        if (volume != 0) {
            volume = 0;
        } else {
            volume = DEFAULT_VOLUME;
        }
    }
}

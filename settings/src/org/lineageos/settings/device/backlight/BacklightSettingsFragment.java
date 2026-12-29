/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.backlight;

import android.content.Context;
import android.os.Bundle;

import androidx.preference.PreferenceScreen;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;
import com.android.settingslib.widget.SliderPreference;

import org.lineageos.settings.device.R;

public class BacklightSettingsFragment extends SettingsBasePreferenceFragment {

    private static final String KEY_BACKLIGHT_COLOR = "backlight_color";

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        final Context context = getPreferenceManager().getContext();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        screen.addPreference(createColorSlider(context));
        setPreferenceScreen(screen);
    }

    private static SliderPreference createColorSlider(Context context) {
        final AmberBacklight backlight = new AmberBacklight(context);
        final SliderPreference slider = new SliderPreference(context);
        slider.setKey(KEY_BACKLIGHT_COLOR);
        slider.setPersistent(false);
        slider.setTitle(R.string.backlight_color_title);
        slider.setTextStart(R.string.backlight_white);
        slider.setTextEnd(R.string.backlight_amber);
        slider.setMax(AmberBacklight.MAX_RATE);
        slider.setValue(backlight.getRate());
        slider.setExtraChangeListener((view, rate, fromUser) -> {
            if (fromUser) {
                backlight.preview((int) rate);
            }
        });
        slider.setOnPreferenceChangeListener((preference, rate) -> {
            backlight.save((Integer) rate);
            return true;
        });
        return slider;
    }
}

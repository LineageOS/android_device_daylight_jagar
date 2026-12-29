/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.backlight;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Bundle;
import android.provider.Settings;

import androidx.preference.PreferenceScreen;

import com.android.settingslib.widget.SettingsBasePreferenceFragment;
import com.android.settingslib.widget.SliderPreference;

import org.lineageos.settings.device.R;

public class BacklightSettingsFragment extends SettingsBasePreferenceFragment {

    private static final int MAX_RATE = Settings.System.SCREEN_BRIGHTNESS_AMBER_RATE_MAX;

    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        final Context context = getPreferenceManager().getContext();
        final PreferenceScreen screen = getPreferenceManager().createPreferenceScreen(context);
        screen.addPreference(createColorSlider(context));
        setPreferenceScreen(screen);
    }

    private static SliderPreference createColorSlider(Context context) {
        final ContentResolver resolver = context.getContentResolver();
        final SliderPreference slider = new SliderPreference(context);
        slider.setKey(Settings.System.SCREEN_BRIGHTNESS_AMBER_RATE);
        slider.setPersistent(false);
        slider.setTitle(R.string.backlight_color_title);
        slider.setTextStart(R.string.backlight_white);
        slider.setTextEnd(R.string.backlight_amber);
        slider.setMax(MAX_RATE);
        slider.setValue(Settings.System.getInt(resolver,
                Settings.System.SCREEN_BRIGHTNESS_AMBER_RATE, 0));
        slider.setUpdatesContinuously(true);
        slider.setOnPreferenceChangeListener((preference, rate) ->
                Settings.System.putInt(resolver, Settings.System.SCREEN_BRIGHTNESS_AMBER_RATE,
                        (Integer) rate));
        return slider;
    }
}

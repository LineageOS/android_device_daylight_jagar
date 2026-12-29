/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.backlight;

import android.content.Context;
import android.util.Range;

import lineageos.hardware.LineageHardwareManager;
import lineageos.hardware.LiveDisplayConfig;
import lineageos.hardware.LiveDisplayManager;

import org.lineageos.internal.util.MathUtils;

/** Maps the amber share of the backlight to the color temperature LiveDisplay works with. */
class AmberBacklight {

    static final int MAX_RATE = 255;

    private final LineageHardwareManager mHardware;
    private final LiveDisplayManager mLiveDisplay;

    AmberBacklight(Context context) {
        mHardware = LineageHardwareManager.getInstance(context);
        mLiveDisplay = LiveDisplayManager.getInstance(context);
    }

    boolean isAvailable() {
        return mHardware.isSupported(LineageHardwareManager.FEATURE_COLOR_BALANCE);
    }

    int getRate() {
        return Math.max(-mHardware.getColorBalance(), 0);
    }

    void preview(int rate) {
        mHardware.setColorBalance(-rate);
    }

    void save(int rate) {
        final int mode = mLiveDisplay.getMode();
        final int temperature = toTemperature(rate);
        if (isNight(mode)) {
            mLiveDisplay.setNightColorTemperature(temperature);
            return;
        }
        mLiveDisplay.setDayColorTemperature(temperature);
        if (mode == LiveDisplayManager.MODE_OFF) {
            mLiveDisplay.setMode(LiveDisplayManager.MODE_DAY);
        }
    }

    private boolean isNight(int mode) {
        return mode == LiveDisplayManager.MODE_NIGHT
                || (mode == LiveDisplayManager.MODE_AUTO && mLiveDisplay.isNightModeEnabled());
    }

    private int toTemperature(int rate) {
        final LiveDisplayConfig config = mLiveDisplay.getConfig();
        final Range<Integer> temperatures = config.getColorTemperatureRange();
        final double[] curve = MathUtils.powerCurve(temperatures.getLower(),
                config.getDefaultDayTemperature(), temperatures.getUpper());
        final double position = (MAX_RATE - rate) / (2.0 * MAX_RATE);
        return (int) Math.round(MathUtils.linearToPowerCurve(curve, position));
    }
}

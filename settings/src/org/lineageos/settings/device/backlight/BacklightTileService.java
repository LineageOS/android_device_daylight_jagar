/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.backlight;

import android.app.AlertDialog;
import android.icu.text.NumberFormat;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.SeekBar;

import org.lineageos.settings.device.R;

public class BacklightTileService extends TileService {

    private AmberBacklight mBacklight;

    @Override
    public void onCreate() {
        super.onCreate();
        mBacklight = new AmberBacklight(this);
    }

    @Override
    public void onStartListening() {
        updateTile(mBacklight.getRate());
    }

    @Override
    public void onClick() {
        final AlertDialog.Builder builder = new AlertDialog.Builder(this,
                android.R.style.Theme_DeviceDefault_Dialog_Alert);
        final View view = LayoutInflater.from(builder.getContext())
                .inflate(R.layout.backlight_dialog, null);
        final SeekBar slider = view.requireViewById(R.id.backlight_slider);
        slider.setMax(AmberBacklight.MAX_RATE);
        slider.setProgress(mBacklight.getRate());
        slider.setOnSeekBarChangeListener(new RateListener());
        showDialog(builder.setTitle(R.string.backlight_color_title)
                .setView(view)
                .setPositiveButton(android.R.string.ok, null)
                .create());
    }

    private void updateTile(int rate) {
        final Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        if (!mBacklight.isAvailable()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
        } else {
            tile.setState(rate > 0 ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.setSubtitle(getString(R.string.backlight_amber_rate,
                    NumberFormat.getPercentInstance()
                            .format((double) rate / AmberBacklight.MAX_RATE)));
        }
        tile.updateTile();
    }

    private class RateListener implements SeekBar.OnSeekBarChangeListener {

        private boolean mIsTracking;

        @Override
        public void onProgressChanged(SeekBar seekBar, int rate, boolean fromUser) {
            if (!fromUser) {
                return;
            }
            mBacklight.preview(rate);
            if (!mIsTracking) {
                save(rate);
            }
        }

        @Override
        public void onStartTrackingTouch(SeekBar seekBar) {
            mIsTracking = true;
        }

        @Override
        public void onStopTrackingTouch(SeekBar seekBar) {
            mIsTracking = false;
            save(seekBar.getProgress());
        }

        private void save(int rate) {
            mBacklight.save(rate);
            updateTile(rate);
        }
    }
}

/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.cover;

import android.content.Context;
import android.provider.Settings;

import com.android.settingslib.drawer.CategoryKey;
import com.android.settingslib.drawer.EntryController;
import com.android.settingslib.drawer.ProviderSwitch;

import org.lineageos.settings.device.R;

class CoverSleepController extends EntryController implements ProviderSwitch {

    private static final String KEY = "cover_sleep";

    private static final int LID_BEHAVIOR_NONE = 0;
    private static final int LID_BEHAVIOR_SLEEP = 1;

    private final Context mContext;

    CoverSleepController(Context context) {
        mContext = context;
    }

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    protected MetaData getMetaData() {
        return new MetaData(CategoryKey.CATEGORY_DISPLAY)
                .setTitle(R.string.cover_sleep_title)
                .setSummary(R.string.cover_sleep_summary);
    }

    @Override
    public boolean isSwitchChecked() {
        return Settings.Global.getInt(mContext.getContentResolver(),
                Settings.Global.LID_BEHAVIOR, LID_BEHAVIOR_NONE) == LID_BEHAVIOR_SLEEP;
    }

    @Override
    public boolean onSwitchCheckedChanged(boolean checked) {
        return Settings.Global.putInt(mContext.getContentResolver(),
                Settings.Global.LID_BEHAVIOR,
                checked ? LID_BEHAVIOR_SLEEP : LID_BEHAVIOR_NONE);
    }

    @Override
    public String getSwitchErrorMessage(boolean attemptedChecked) {
        return mContext.getString(R.string.cover_sleep_error);
    }
}

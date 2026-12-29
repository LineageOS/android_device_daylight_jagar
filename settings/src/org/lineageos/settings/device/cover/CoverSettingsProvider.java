/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.cover;

import com.android.settingslib.drawer.EntriesProvider;
import com.android.settingslib.drawer.EntryController;

import java.util.List;

public class CoverSettingsProvider extends EntriesProvider {

    @Override
    protected List<? extends EntryController> createEntryControllers() {
        return List.of(new CoverSleepController(getContext()));
    }
}

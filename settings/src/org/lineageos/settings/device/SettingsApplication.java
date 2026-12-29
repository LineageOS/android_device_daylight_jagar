/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device;

import android.app.Application;
import android.os.UserHandle;

import org.lineageos.settings.device.pogo.PogoDockMonitor;

public class SettingsApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        if (UserHandle.myUserId() == UserHandle.USER_SYSTEM) {
            new PogoDockMonitor(this).start();
        }
    }
}

/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.UserHandle;

import org.lineageos.settings.device.R;

class DockNotification {

    static final String ACTION_CHOOSE_SOURCE =
            "org.lineageos.settings.device.action.CHOOSE_USB_SOURCE";

    private static final String CHANNEL_ID = "pogo_dock";
    private static final int NOTIFICATION_ID = 1;

    private final Context mContext;
    private final NotificationManager mNotificationManager;

    DockNotification(Context context) {
        mContext = context;
        mNotificationManager = context.getSystemService(NotificationManager.class);
        mNotificationManager.createNotificationChannel(new NotificationChannel(CHANNEL_ID,
                context.getString(R.string.dock_channel_name),
                NotificationManager.IMPORTANCE_HIGH));
    }

    void show(boolean canChooseSource) {
        final Notification.Builder builder = new Notification.Builder(mContext, CHANNEL_ID)
                .setSmallIcon(com.android.internal.R.drawable.stat_sys_data_usb)
                .setContentTitle(mContext.getString(R.string.dock_attached_title))
                .setOnlyAlertOnce(true)
                .setOngoing(true);
        if (canChooseSource) {
            builder.setContentText(mContext.getString(R.string.dock_choose_source))
                    .setContentIntent(createChooseSourceIntent());
        }
        mNotificationManager.notifyAsUser(null, NOTIFICATION_ID, builder.build(),
                UserHandle.ALL);
    }

    void cancel() {
        mNotificationManager.cancelAsUser(null, NOTIFICATION_ID, UserHandle.ALL);
    }

    private PendingIntent createChooseSourceIntent() {
        final Intent intent = new Intent(ACTION_CHOOSE_SOURCE)
                .setPackage(mContext.getPackageName());
        return PendingIntent.getBroadcast(mContext, 0, intent, PendingIntent.FLAG_IMMUTABLE);
    }
}

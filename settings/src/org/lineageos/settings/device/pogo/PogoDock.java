/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

import android.os.FileUtils;
import android.util.Log;

import java.io.File;
import java.io.IOException;

final class PogoDock {

    private static final String TAG = "PogoDock";

    private static final File POGO_ID = new File("/proc/mtk_typec/pogo_id");
    private static final File TYPE_C_MODE = new File("/proc/mtk_typec/typec_mode");
    private static final File USB_SOURCE = new File("/proc/mtk_typec/1usbsel");

    private static final String POGO_ID_ATTACHED = "0";
    private static final String TYPE_C_HOST = "1";
    private static final String TYPE_C_DEVICE = "2";

    private PogoDock() {
    }

    private static boolean isAttached() {
        return POGO_ID_ATTACHED.equals(read(POGO_ID));
    }

    static DockState readState() {
        final String typeCMode = read(TYPE_C_MODE);
        final boolean isTypeCInUse =
                TYPE_C_HOST.equals(typeCMode) || TYPE_C_DEVICE.equals(typeCMode);
        final UsbSource source = UsbSource.POGO.value.equals(read(USB_SOURCE))
                ? UsbSource.POGO : UsbSource.TYPE_C;
        return new DockState(isAttached(), isTypeCInUse, source);
    }

    static void selectSource(UsbSource source) {
        try {
            FileUtils.stringToFile(USB_SOURCE, source.value);
        } catch (IOException e) {
            Log.e(TAG, "Cannot switch USB to " + source, e);
        }
    }

    private static String read(File file) {
        try {
            return FileUtils.readTextFile(file, 0, null).trim();
        } catch (IOException e) {
            Log.w(TAG, "Cannot read " + file, e);
            return "";
        }
    }
}

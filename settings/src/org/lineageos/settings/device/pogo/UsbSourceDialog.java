/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

import android.app.AlertDialog;
import android.content.Context;
import android.view.WindowManager;

import org.lineageos.settings.device.R;

import java.util.function.Consumer;

class UsbSourceDialog {

    private final AlertDialog mDialog;

    UsbSourceDialog(Context context, Consumer<UsbSource> onSourceSelected) {
        mDialog = new AlertDialog.Builder(context,
                android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(R.string.usb_source_title)
                .setMessage(R.string.usb_source_message)
                .setPositiveButton(R.string.usb_source_pogo,
                        (dialog, which) -> onSourceSelected.accept(UsbSource.POGO))
                .setNegativeButton(R.string.usb_source_type_c,
                        (dialog, which) -> onSourceSelected.accept(UsbSource.TYPE_C))
                .create();
        mDialog.getWindow().setType(WindowManager.LayoutParams.TYPE_STATUS_BAR_SUB_PANEL);
    }

    void show() {
        mDialog.show();
    }

    void dismiss() {
        mDialog.dismiss();
    }
}

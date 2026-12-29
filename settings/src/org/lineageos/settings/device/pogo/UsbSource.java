/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

import org.lineageos.settings.device.R;

public enum UsbSource {
    TYPE_C("0", R.string.usb_source_changed_type_c),
    POGO("1", R.string.usb_source_changed_pogo);

    final String value;
    final int changedMessageResId;

    UsbSource(String value, int changedMessageResId) {
        this.value = value;
        this.changedMessageResId = changedMessageResId;
    }
}

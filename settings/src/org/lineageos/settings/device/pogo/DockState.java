/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

record DockState(boolean isAttached, boolean isTypeCInUse, UsbSource source) {

    boolean hasConflict() {
        return isAttached && isTypeCInUse;
    }
}

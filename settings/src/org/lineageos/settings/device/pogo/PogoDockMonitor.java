/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.settings.device.pogo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.UEventObserver;
import android.widget.Toast;

public class PogoDockMonitor {

    private static final String DOCK_UEVENT_MATCH = "DEVPATH=/devices/virtual/pogoc/pogod";

    private final Context mContext;
    private final DockNotification mNotification;
    private final Handler mMainHandler = new Handler(Looper.getMainLooper());
    private final Handler mDockHandler;

    private DockState mState;
    private UsbSourceDialog mDialog;

    private final UEventObserver mDockObserver = new UEventObserver() {
        @Override
        public void onUEvent(UEvent event) {
            mDockHandler.post(PogoDockMonitor.this::refresh);
        }
    };

    private final BroadcastReceiver mChooseSourceReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mState != null && mState.hasConflict()) {
                showDialog();
            }
        }
    };

    public PogoDockMonitor(Context context) {
        mContext = context;
        mNotification = new DockNotification(context);
        final HandlerThread dockThread = new HandlerThread("PogoDock");
        dockThread.start();
        mDockHandler = new Handler(dockThread.getLooper());
    }

    public void start() {
        mContext.registerReceiver(mChooseSourceReceiver,
                new IntentFilter(DockNotification.ACTION_CHOOSE_SOURCE),
                Context.RECEIVER_NOT_EXPORTED);
        mDockObserver.startObserving(DOCK_UEVENT_MATCH);
        mDockHandler.post(this::refresh);
    }

    private void refresh() {
        final DockState state = PogoDock.readState();
        mMainHandler.post(() -> onStateRead(state));
    }

    private void onStateRead(DockState state) {
        final DockState previous = mState;
        if (state.equals(previous)) {
            return;
        }
        mState = state;
        updateNotification();
        if (!state.hasConflict()) {
            dismissDialog();
        } else if (previous != null && !previous.hasConflict()) {
            showDialog();
        }
        if (previous != null && previous.source() != state.source()) {
            Toast.makeText(mContext, state.source().changedMessageResId, Toast.LENGTH_SHORT)
                    .show();
        }
    }

    private void updateNotification() {
        if (mState.isAttached()) {
            mNotification.show(mState.hasConflict());
        } else {
            mNotification.cancel();
        }
    }

    private void showDialog() {
        dismissDialog();
        mDialog = new UsbSourceDialog(mContext, this::selectSource);
        mDialog.show();
    }

    private void dismissDialog() {
        if (mDialog != null) {
            mDialog.dismiss();
            mDialog = null;
        }
    }

    private void selectSource(UsbSource source) {
        mDockHandler.post(() -> PogoDock.selectSource(source));
    }
}

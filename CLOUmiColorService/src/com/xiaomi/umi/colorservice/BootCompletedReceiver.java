/*
 * Copyright (C) 2026 The CLO-UMI Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package com.xiaomi.umi.colorservice;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

public class BootCompletedReceiver extends BroadcastReceiver {
    private static final String TAG = "CLOUmiColorService";

    @Override
    public void onReceive(Context context, Intent intent) {
        Log.d(TAG, "onReceive: " + intent.getAction());
        ColorService.startService(context);
    }
}

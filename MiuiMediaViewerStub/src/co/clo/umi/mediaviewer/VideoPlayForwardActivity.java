/*
 * Copyright (C) 2026 The CLO-UMI Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package co.clo.umi.mediaviewer;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ContentUris;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

/**
 * Forwards MiuiCamera's com.miui.mediaviewer.VIDEO_PLAY intent to a regular
 * ACTION_VIEW (system resolver, with "Just once" / "Always"). We stay alive
 * until the player returns so MiuiCamera's read grant is still valid when the
 * resolver launches the picked app on our behalf.
 */
public class VideoPlayForwardActivity extends Activity {
    private static final String TAG = "MiuiMediaViewerStub";
    private static final int REQUEST_PLAY = 1;

    private boolean mWaiting;
    private boolean mResumedOnce;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final Intent in = getIntent();
        Uri uri = in != null ? in.getData() : null;
        Log.i(TAG, "VIDEO_PLAY uri=" + uri + " type=" + (in != null ? in.getType() : null)
                + " flags=0x" + (in != null ? Integer.toHexString(in.getFlags()) : "0"));
        if (uri == null) {
            finish();
            return;
        }

        uri = toMediaStoreUri(uri);

        String type = null;
        try {
            type = getContentResolver().getType(uri);
        } catch (RuntimeException e) {
            Log.w(TAG, "getType failed for " + uri, e);
        }
        if (type == null || !type.startsWith("video/")) {
            type = "video/*";
        }

        final Intent view = new Intent(Intent.ACTION_VIEW);
        view.setDataAndType(uri, type);
        view.setClipData(ClipData.newRawUri(null, uri));
        view.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        // The system resolver starts the picked app as us (startActivityAsCaller),
        // so we must still hold MiuiCamera's read grant at that point: stay alive
        // (invisible) until the player returns instead of finishing right away.
        Log.i(TAG, "forwarding " + uri + " as " + type);
        try {
            startActivityForResult(view, REQUEST_PLAY);
            mWaiting = true;
        } catch (ActivityNotFoundException | SecurityException e) {
            Log.w(TAG, "No app can play " + uri, e);
            Toast.makeText(this, "No app can play this video", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PLAY) {
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Back from the resolver without picking anything.
        if (mWaiting && mResumedOnce) {
            finish();
        }
        mResumedOnce = true;
    }

    /** Maps file:// or a _data path to its MediaStore content:// uri when possible. */
    private Uri toMediaStoreUri(Uri uri) {
        if (!"file".equals(uri.getScheme()) || uri.getPath() == null) {
            return uri;
        }
        final Uri base = MediaStore.Video.Media.EXTERNAL_CONTENT_URI;
        try (Cursor c = getContentResolver().query(base,
                new String[] { MediaStore.Video.Media._ID },
                MediaStore.Video.Media.DATA + "=?", new String[] { uri.getPath() }, null)) {
            if (c != null && c.moveToFirst()) {
                final Uri out = ContentUris.withAppendedId(base, c.getLong(0));
                Log.i(TAG, "mapped " + uri + " -> " + out);
                return out;
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "MediaStore lookup failed for " + uri, e);
        }
        return uri;
    }
}

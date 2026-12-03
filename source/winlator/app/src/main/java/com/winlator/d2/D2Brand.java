package com.winlator.d2;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

final class D2Brand {
    static {
        System.loadLibrary("winlator");
    }

    private D2Brand() {}

    static native String label();

    static native String url();

    static native String repoLabel();

    static native String repoUrl();

    static void open(Context context) {
        openUrl(context, url());
    }

    static void openRepo(Context context) {
        openUrl(context, repoUrl());
    }

    private static void openUrl(Context context, String target) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(target));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        }
        catch (Exception e) {
            Toast.makeText(context, target, Toast.LENGTH_SHORT).show();
        }
    }
}

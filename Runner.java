package com.aresb.arez;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Runs ADB shell commands off the UI thread and reports the result to a status label. */
public final class Runner {
    private static final ExecutorService POOL = Executors.newSingleThreadExecutor();
    private static final Handler UI = new Handler(Looper.getMainLooper());

    public interface Callback { void done(String text); }

    private Runner() { }

    public static void exec(Context ctx, String command, TextView status) {
        exec(ctx, command, text -> { if (status != null) status.setText(text); });
    }

    public static void exec(Context ctx, String command, Callback cb) {
        POOL.execute(() -> {
            String result;
            try {
                ArezAdb adb = ArezAdb.get(ctx);
                if (!adb.isConnected()) {
                    result = "Not connected - open Arez and connect first";
                } else {
                    String out = adb.shell(command);
                    result = out.isEmpty() ? "OK" : out;
                }
            } catch (Throwable t) {
                result = "Error: " + t.getMessage();
            }
            final String r = result;
            UI.post(() -> cb.done(r));
        });
    }
}

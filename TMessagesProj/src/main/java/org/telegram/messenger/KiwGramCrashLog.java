package org.telegram.messenger;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Application;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.Log;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Date;

/**
 * KiwGram crash log: saves the full stack trace synchronously before the
 * process dies, then shows it on the next launch so it can be screenshotted
 * and sent to master. It never swallows the crash: the previous handler
 * still runs afterwards.
 */
public final class KiwGramCrashLog {
    private static boolean installed;
    private static boolean shown;

    private KiwGramCrashLog() {
    }

    public static synchronized void install(Context context) {
        if (installed || context == null) {
            return;
        }
        installed = true;
        final Context app = context.getApplicationContext();
        final Thread.UncaughtExceptionHandler pastHandler = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, exception) -> {
            try {
                String trace = "KiwGram crash\nWaktu: " + new Date()
                        + "\nThread: " + thread.getName() + "\n\n"
                        + Log.getStackTraceString(exception);
                // commit(), not apply(): the process is about to die.
                app.getSharedPreferences("kiwgram_crash", Context.MODE_PRIVATE)
                        .edit().putString("last", trace).commit();
            } catch (Throwable ignored) {
            }
            try {
                FileLog.fatal(exception, false);
            } catch (Throwable ignored) {
            }
            if (pastHandler != null) {
                pastHandler.uncaughtException(thread, exception);
            }
        });
        if (app instanceof Application) {
            ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override public void onActivityCreated(Activity activity, Bundle state) { }
                @Override public void onActivityStarted(Activity activity) { }
                @Override public void onActivityResumed(Activity activity) { showIfAny(activity); }
                @Override public void onActivityPaused(Activity activity) { }
                @Override public void onActivityStopped(Activity activity) { }
                @Override public void onActivitySaveInstanceState(Activity activity, Bundle state) { }
                @Override public void onActivityDestroyed(Activity activity) { }
            });
        }
    }

    private static void showIfAny(Activity activity) {
        if (shown || activity == null || activity.isFinishing()) {
            return;
        }
        final SharedPreferences prefs = activity.getSharedPreferences("kiwgram_crash", Context.MODE_PRIVATE);
        final String trace = prefs.getString("last", null);
        if (trace == null || trace.isEmpty()) {
            return;
        }
        shown = true;
        TextView text = new TextView(activity);
        text.setText(trace + "\n\nScreenshot layar ini lalu kirim ke master.");
        text.setTypeface(Typeface.MONOSPACE);
        text.setTextSize(11);
        text.setTextIsSelectable(true);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        text.setPadding(pad, pad, pad, pad);
        ScrollView scroll = new ScrollView(activity);
        scroll.addView(text);
        new AlertDialog.Builder(activity)
                .setTitle("KiwGram Crash Log")
                .setView(scroll)
                .setPositiveButton("Tutup & Hapus", (dialog, which) -> prefs.edit().remove("last").apply())
                .setNeutralButton("Salin", (dialog, which) -> {
                    ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard != null) {
                        clipboard.setPrimaryClip(ClipData.newPlainText("KiwGram crash", trace));
                    }
                })
                .show();
    }
}

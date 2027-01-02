package io.github.lenghloh.beautywidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.RemoteViews;

public class ClockWidget extends AppWidgetProvider {
    static SharedPreferences settings(Context context) {
        // Preserve v1.0 transparency keys during an in-place upgrade.
        return context.getSharedPreferences("transparency", Context.MODE_PRIVATE);
    }

    static void show(Context context, int id, boolean light) {
        SharedPreferences prefs = settings(context);
        int percent = prefs.getInt(String.valueOf(id), 100);
        int mode = prefs.getInt("mode:" + id, Dial.AUTO);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.clock);
        views.setIcon(R.id.clock, "setDial", Dial.make(percent, mode, light));
        Intent edit = new Intent(context, Opacity.class)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(context, id, edit,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        AppWidgetManager.getInstance(context).updateAppWidget(id, views);
    }

    @Override public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)
                || Intent.ACTION_WALLPAPER_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            onUpdate(context, manager, manager.getAppWidgetIds(
                    new ComponentName(context, ClockWidget.class)));
        } else {
            super.onReceive(context, intent);
        }
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        if (ids.length == 0) return;
        PendingResult pending = goAsync();
        new Thread(() -> {
            try {
                boolean light = Dial.lightWallpaper(context);
                for (int id : ids) {
                    if (manager.getAppWidgetInfo(id) != null) show(context, id, light);
                }
            } finally {
                if (pending != null) pending.finish();
            }
        }, "clock-dial").start();
    }

    @Override public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
                                                  int id, Bundle options) {
        onUpdate(context, manager, new int[]{id});
    }

    @Override public void onDeleted(Context context, int[] ids) {
        SharedPreferences.Editor editor = settings(context).edit();
        for (int id : ids) editor.remove(String.valueOf(id)).remove("mode:" + id);
        editor.apply();
    }
}

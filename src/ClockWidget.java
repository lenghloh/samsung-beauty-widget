package io.github.lenghloh.beautywidget;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.RemoteViews;

public class ClockWidget extends AppWidgetProvider {
    static SharedPreferences settings(Context context) {
        return context.getSharedPreferences("transparency", Context.MODE_PRIVATE);
    }

    static void show(Context context, int id) {
        int percent = settings(context).getInt(String.valueOf(id), 100);
        RemoteViews views = new RemoteViews(context.getPackageName(), R.layout.clock);
        views.setViewVisibility(R.id.plate, percent == 100 ? View.GONE : View.VISIBLE);
        views.setInt(R.id.plate, "setImageAlpha", Math.round((100 - percent) * 2.55f));
        Intent edit = new Intent(context, Opacity.class)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        views.setOnClickPendingIntent(R.id.root, PendingIntent.getActivity(context, id, edit,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
        AppWidgetManager.getInstance(context).updateAppWidget(id, views);
    }

    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) show(context, id);
    }

    @Override public void onDeleted(Context context, int[] ids) {
        SharedPreferences.Editor editor = settings(context).edit();
        for (int id : ids) editor.remove(String.valueOf(id));
        editor.apply();
    }
}

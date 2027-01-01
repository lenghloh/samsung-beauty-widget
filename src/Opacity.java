package io.github.lenghloh.beautywidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

public class Opacity extends Activity {
    private int id;
    private SeekBar slider;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (id == 0 || AppWidgetManager.getInstance(this).getAppWidgetInfo(id) == null) {
            finish();
            return;
        }
        setTitle("表盘背景透明度");
        int pad = Math.round(20 * getResources().getDisplayMetrics().density);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(pad, pad, pad, pad);
        box.setMinimumWidth(14 * pad);
        TextView value = new TextView(this);
        value.setTextSize(18);
        box.addView(value);
        slider = new SeekBar(this);
        slider.setMax(100);
        slider.setContentDescription("背景透明度");
        slider.setProgress(state == null
                ? ClockWidget.settings(this).getInt(String.valueOf(id), 100)
                : state.getInt("value"));
        value.setText(label(slider.getProgress()));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int p, boolean user) { value.setText(label(p)); }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) {}
        });
        box.addView(slider, -1, 3 * pad);
        Button save = new Button(this);
        save.setText("应用");
        save.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ClockWidget.settings(Opacity.this).edit()
                        .putInt(String.valueOf(id), slider.getProgress()).apply();
                ClockWidget.show(Opacity.this, id);
                finish();
            }
        });
        box.addView(save);
        setContentView(box);
    }

    private String label(int p) {
        return p + "%" + (p == 100 ? "  ·  完全透明" : p == 0 ? "  ·  不透明" : "");
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        if (slider != null) state.putInt("value", slider.getProgress());
    }
}

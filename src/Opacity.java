package io.github.lenghloh.beautywidget;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

@SuppressWarnings("deprecation")
public class Opacity extends Activity {
    private static final int ACCENT = 0xff77355f, MUTED = 0xff655a70;
    private static final int FILL = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;
    private final Button[] choices = new Button[3];
    private int id, mode, background;
    private boolean light;
    private SeekBar slider;
    private AnalogClock clock;
    private TextView value, status;
    private Button update, releaseLink;
    private String version;

    private int dp(int size) {
        return Math.round(size * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int radius, int... colors) {
        GradientDrawable shape = new GradientDrawable(GradientDrawable.Orientation.TL_BR, colors);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private TextView text(String label, int size, int color) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    private Button button(String label, View.OnClickListener action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setMinimumWidth(0);
        b.setMinWidth(0);
        b.setMinHeight(dp(48));
        b.setTextColor(ACCENT);
        b.setOnClickListener(action);
        b.setBackgroundResource(android.R.drawable.list_selector_background);
        return b;
    }

    private LinearLayout row(LinearLayout box, int top) {
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, dp(top), 0, 0);
        box.addView(line, FILL, WRAP);
        return line;
    }

    private static void stretch(LinearLayout row, View view) {
        row.addView(view, new LinearLayout.LayoutParams(0, WRAP, 1));
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (id == 0 || AppWidgetManager.getInstance(this).getAppWidgetInfo(id) == null) {
            finish();
            return;
        }
        try {
            version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            finish();
            return;
        }
        SharedPreferences prefs = ClockWidget.settings(this);
        mode = state == null ? prefs.getInt("mode:" + id, Dial.AUTO) : state.getInt("mode");
        if (state != null) background = state.getInt("background");
        ScrollView scroll = new ScrollView(this);
        scroll.setBackground(rounded(26, 0xfffffbff, 0xfffaf7ff));
        scroll.setClipToOutline(true);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(16), dp(20), dp(12));
        scroll.addView(box, FILL, WRAP);
        LinearLayout title = row(box, 0);
        TextView heading = text("昔涟 · 时钟设置", 20, Dial.INK);
        heading.setTypeface(Typeface.DEFAULT_BOLD);
        stretch(title, heading);
        title.addView(text("2 × 2", 14, MUTED));

        View preview = getLayoutInflater().inflate(R.layout.clock, box, false);
        clock = preview.findViewById(R.id.clock);
        FrameLayout sample = new FrameLayout(this);
        sample.addView(preview, new FrameLayout.LayoutParams(dp(144), dp(144), Gravity.CENTER));
        LinearLayout.LayoutParams panel = new LinearLayout.LayoutParams(FILL, dp(164));
        panel.topMargin = dp(14);
        box.addView(sample, panel);
        sample.setContentDescription("切换预览背景，保持实际壁纸设置");
        sample.setOnClickListener(v -> {
            background = (background + 1) % 3;
            paintSample(sample);
        });
        paintSample(sample);
        TextView hint = text("轻点预览切换底图 · 自动配色以主屏为准", 12, MUTED);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(6), 0, dp(14));
        box.addView(hint);

        box.addView(text("数字颜色", 15, Dial.INK));
        LinearLayout group = row(box, 6);
        String[] labels = {"自动", "珠白", "梅紫"};
        for (int i = 0; i < choices.length; i++) {
            final int selected = i;
            choices[i] = button(labels[i], v -> {
                mode = selected;
                render();
            });
            stretch(group, choices[i]);
        }

        LinearLayout opacity = row(box, 16);
        stretch(opacity, text("背景透明度", 15, Dial.INK));
        value = text("", 15, ACCENT);
        opacity.addView(value);
        slider = new SeekBar(this);
        slider.setMax(100);
        slider.setContentDescription("背景透明度");
        slider.setProgress(state == null ? prefs.getInt(String.valueOf(id), 100) : state.getInt("value"));
        slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar bar, int p, boolean user) {
                value.setText(label(p));
                clock.removeCallbacks(redraw);
                clock.postDelayed(redraw, 45);
            }
            public void onStartTrackingTouch(SeekBar bar) {}
            public void onStopTrackingTouch(SeekBar bar) { render(); }
        });
        box.addView(slider, FILL, dp(48));
        render();

        LinearLayout actions = row(box, 0);
        stretch(actions, button("取消", v -> finish()));
        Button save = button("应用设置", v -> {
            prefs.edit().putInt(String.valueOf(id), slider.getProgress())
                    .putInt("mode:" + id, mode).apply();
            ClockWidget.show(this, id, light);
            finish();
        });
        save.setBackground(rounded(24, ACCENT, 0xff604379));
        save.setTextColor(Dial.WHITE);
        stretch(actions, save);
        LinearLayout footer = row(box, 12);
        stretch(footer, text("当前版本  " + version, 13, MUTED));
        update = button("检查更新", v -> checkUpdates());
        footer.addView(update);
        status = text("", 13, MUTED);
        status.setVisibility(View.GONE);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        box.addView(status);
        releaseLink = button("", null);
        releaseLink.setVisibility(View.GONE);
        box.addView(releaseLink, FILL, WRAP);
        box.addView(text("作者自用 · 非官方作品 · 仅手动检查更新时访问 GitHub", 12, MUTED));
        setContentView(scroll);
        getWindow().setLayout(Math.min(dp(382), getResources().getDisplayMetrics().widthPixels - dp(24)), WRAP);

        new Thread(() -> {
            boolean hintLight = Dial.lightWallpaper(getApplicationContext());
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) return;
                light = hintLight;
                render();
            });
        }, "wallpaper-hints").start();
    }

    private void paintSample(View sample) {
        int[][] palettes = {
            {0xffffdeed, 0xffd0c6ef, 0xff8ebbd6},
            {0xfffefbfa, 0xfff8ede7},
            {0xff44345f, 0xff161831}
        };
        sample.setBackground(rounded(18, palettes[background]));
    }

    private final Runnable redraw = this::render;

    private void render() {
        clock.removeCallbacks(redraw);
        int p = slider.getProgress();
        value.setText(label(p));
        clock.setDial(Dial.make(p, mode, light));
        for (int i = 0; i < choices.length; i++) {
            boolean active = i == mode;
            choices[i].setSelected(active);
            choices[i].setTextColor(active ? ACCENT : MUTED);
            choices[i].setTypeface(active ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            choices[i].setBackground(active ? rounded(24, 0xfff8dce9, 0xffeae0fa) : null);
        }
    }

    private String label(int p) {
        return p == 100 ? "完全透明  100%" : p + "%";
    }

    private void checkUpdates() {
        update.setEnabled(false);
        update.setText("检查中…");
        status.setVisibility(View.GONE);
        releaseLink.setVisibility(View.GONE);
        new Thread(() -> {
            try {
                String tag = Releases.check(version);
                runOnUiThread(() -> showResult(tag, false));
            } catch (Exception e) {
                runOnUiThread(() -> showResult(null, true));
            }
        }, "github-release").start();
    }

    private void showResult(String tag, boolean failed) {
        if (isFinishing() || isDestroyed()) return;
        update.setEnabled(true);
        update.setText("检查更新");
        status.setVisibility(View.VISIBLE);
        if (failed) status.setText("无法检查更新。请稍后重试，或打开 GitHub 查看。");
        else if (tag == null) status.setText("已是最新版本");
        else status.setText("发现 " + tag + "，下载后请打开 APK 确认安装。");
        if (failed || tag != null) {
            releaseLink.setVisibility(View.VISIBLE);
            releaseLink.setText(failed ? "查看发布页" : "下载 " + tag);
            releaseLink.setOnClickListener(v -> {
                try {
                    Uri uri = Uri.parse(failed ? Releases.PAGE : Releases.download(tag));
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                } catch (ActivityNotFoundException e) {
                    status.setText("未找到浏览器，请安装浏览器后重试。");
                }
            });
        }
        View target = releaseLink.getVisibility() == View.VISIBLE ? releaseLink : status;
        target.post(() -> target.requestRectangleOnScreen(
                new android.graphics.Rect(0, 0, target.getWidth(), target.getHeight())));
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("mode", mode);
        state.putInt("background", background);
        if (slider != null) state.putInt("value", slider.getProgress());
    }
}

package io.github.lenghloh.beautywidget;

import android.app.WallpaperColors;
import android.app.WallpaperManager;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.Icon;

/** One small raster per refresh. The system clock rotates the hands independently. */
final class Dial {
    static final int AUTO = 0, PEARL = 1, PLUM = 2;
    static final int INK = 0xff291d40, WHITE = 0xfffffbfa;
    private static final int SIDE = 480;

    static boolean lightWallpaper(Context context) {
        try {
            WallpaperColors colors = WallpaperManager.getInstance(context)
                    .getWallpaperColors(WallpaperManager.FLAG_SYSTEM);
            return colors != null &&
                    (colors.getColorHints() & WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0;
        } catch (RuntimeException unavailable) {
            // Some launchers / profiles don't supply hints. Always keep the outline.
            return false;
        }
    }

    static Icon make(int transparency, int mode, boolean light) {
        Bitmap bitmap = Bitmap.createBitmap(SIDE, SIDE, Bitmap.Config.ARGB_8888);
        // Android scales the three xxxhdpi, 800px hands to 200dp intrinsic size.
        bitmap.setDensity(SIDE * 160 / 200);
        Canvas canvas = new Canvas(bitmap);
        canvas.scale(SIDE / 800f, SIDE / 800f);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG);
        if (transparency < 100) {
            p.setColor(INK);
            p.setAlpha(Math.round((100 - transparency) * 2.55f));
            canvas.drawCircle(400, 400, 398, p);
        }
        boolean dark = mode == PLUM || (mode == AUTO && light && transparency >= 65);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        p.setTextSize(94);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeWidth(14);
        Rect bounds = new Rect();
        // Apply one fit factor to the entire face, including wide vendor fonts.
        float fit = 1f;
        for (int i = 1; i <= 12; i++) {
            String s = Integer.toString(i);
            p.getTextBounds(s, 0, s.length(), bounds);
            fit = Math.min(fit, Math.min(112f / Math.max(1, bounds.width()),
                                         76f / Math.max(1, bounds.height())));
        }
        p.setTextSize(94 * fit);
        for (int i = 1; i <= 12; i++) {
            String s = Integer.toString(i);
            p.getTextBounds(s, 0, s.length(), bounds);
            double a = Math.PI * i / 6;
            float x = (float) (400 + 338 * Math.sin(a)) - bounds.exactCenterX();
            float y = (float) (400 - 338 * Math.cos(a)) - bounds.exactCenterY();
            p.setStyle(Paint.Style.STROKE);
            p.setColor(dark ? WHITE : INK);
            canvas.drawText(s, x, y, p);
            p.setStyle(Paint.Style.FILL);
            p.setColor(dark ? INK : WHITE);
            canvas.drawText(s, x, y, p);
        }
        return Icon.createWithBitmap(bitmap);
    }
}

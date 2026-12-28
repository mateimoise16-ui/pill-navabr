package com.custom.pillnavbar;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

public class NavBarService extends AccessibilityService {

    private WindowManager windowManager;
    private View barRoot;

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                try {
                    showBar();
                } catch (Throwable t) {
                    Toast.makeText(
                        getApplicationContext(),
                        "Pill error: " + t.getClass().getSimpleName() + ": " + t.getMessage(),
                        Toast.LENGTH_LONG
                    ).show();
                }
            }
        });
    }

    private Bitmap decodeBlackAndWhitePill(int reqWidth, int reqHeight) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(getResources(), R.drawable.navbar_pill, bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null;

        int sample = 1;
        while (bounds.outWidth / (sample * 2) >= reqWidth
                && bounds.outHeight / (sample * 2) >= reqHeight) {
            sample *= 2;
        }

        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        opts.inMutable = true;
        Bitmap src = BitmapFactory.decodeResource(getResources(), R.drawable.navbar_pill, opts);
        if (src == null) return null;

        Bitmap bmp = src.isMutable() ? src : src.copy(Bitmap.Config.ARGB_8888, true);
        int w = bmp.getWidth();
        int h = bmp.getHeight();
        int[] pixels = new int[w * h];
        bmp.getPixels(pixels, 0, w, 0, 0, w, h);

        int pillBlack = Color.parseColor("#11161A");
        for (int i = 0; i < pixels.length; i++) {
            int c = pixels[i];
            int a = Color.alpha(c);
            if (a < 20) {
                pixels[i] = Color.TRANSPARENT;
                continue;
            }
            int r = Color.red(c);
            int g = Color.green(c);
            int b = Color.blue(c);
            int max = Math.max(r, Math.max(g, b));
            int min = Math.min(r, Math.min(g, b));
            int sat = max - min;
            int lum = (r + g + b) / 3;

            if (lum > 125 && sat < 35) {
                pixels[i] = Color.argb(a, 255, 255, 255);
            } else {
                pixels[i] = Color.argb(a, Color.red(pillBlack), Color.green(pillBlack), Color.blue(pillBlack));
            }
        }

        bmp.setPixels(pixels, 0, w, 0, 0, w, h);
        return bmp;
    }

    private void showBar() {
        if (barRoot != null) return;

        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        float density = getResources().getDisplayMetrics().density;
        int screenWidthPx = getResources().getDisplayMetrics().widthPixels;
        int barHeightPx = (int) (72 * density);
        float radius = 36f * density;

        FrameLayout root = new FrameLayout(this);

        GradientDrawable pillBg = new GradientDrawable();
        pillBg.setShape(GradientDrawable.RECTANGLE);
        pillBg.setCornerRadius(radius);
        pillBg.setColor(Color.parseColor("#11161A"));
        root.setBackground(pillBg);
        root.setClipToOutline(true);

        ImageView bg = new ImageView(this);
        Bitmap bmp = decodeBlackAndWhitePill(screenWidthPx, barHeightPx);
        if (bmp != null) {
            bg.setImageBitmap(bmp);
        }
        bg.setScaleType(ImageView.ScaleType.FIT_XY);
        root.addView(bg, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        View borderOverlay = new View(this);
        GradientDrawable greenRim = new GradientDrawable();
        greenRim.setShape(GradientDrawable.RECTANGLE);
        greenRim.setCornerRadius(radius);
        greenRim.setColor(Color.TRANSPARENT);
        greenRim.setStroke((int) (5 * density), Color.parseColor("#4CE04B"));
        borderOverlay.setBackground(greenRim);
        root.addView(borderOverlay, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        LinearLayout touchRow = new LinearLayout(this);
        touchRow.setOrientation(LinearLayout.HORIZONTAL);

        for (int i = 0; i < 4; i++) {
            final int index = i;
            View zone = new View(this);
            zone.setClickable(true);
            zone.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                    if (index == 0) {
                        performGlobalAction(GLOBAL_ACTION_HOME);
                    } else if (index == 1) {
                        performGlobalAction(GLOBAL_ACTION_RECENTS);
                    } else if (index == 2) {
                        openSearch();
                    } else {
                        performGlobalAction(GLOBAL_ACTION_BACK);
                    }
                }
            });
            touchRow.addView(zone, new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1f
            ));
        }

        root.addView(touchRow, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ));

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            barHeightPx,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.BOTTOM;
        params.y = 0;

        windowManager.addView(root, params);
        barRoot = root;
    }

    private void openSearch() {
        try {
            Intent intent = new Intent(Intent.ACTION_WEB_SEARCH);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Throwable ignored) {
        }
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
    public void onInterrupt() {}

    @Override
    public void onDestroy() {
        if (barRoot != null && windowManager != null) {
            try {
                windowManager.removeView(barRoot);
            } catch (Throwable ignored) {
            }
        }
        barRoot = null;
        super.onDestroy();
    }
}

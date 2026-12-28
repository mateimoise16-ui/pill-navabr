private void showBar() {
        if (barRoot != null) return;

        windowManager = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        float density = getResources().getDisplayMetrics().density;
        int screenWidthPx = getResources().getDisplayMetrics().widthPixels;
        int barHeightPx = (int) (72 * density);

        FrameLayout root = new FrameLayout(this);

        ImageView bg = new ImageView(this);
        Bitmap bmp = decodeScaledPill(screenWidthPx, barHeightPx);
        if (bmp != null) {
            bg.setImageBitmap(bmp);
        }
        bg.setScaleType(ImageView.ScaleType.FIT_XY);
        root.addView(bg, new FrameLayout.LayoutParams(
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

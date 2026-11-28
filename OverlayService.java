package com.aresb.arez;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Floating, draggable tool panel that stays on top of other apps. */
public class OverlayService extends Service {
    private WindowManager wm;
    private View overlay;
    private WindowManager.LayoutParams lp;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override
    public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        float d = getResources().getDisplayMetrics().density;

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackground(Ui.round(Ui.BG_OVERLAY, Ui.ACCENT, 20, this));
        box.setPadding((int) (12 * d), (int) (8 * d), (int) (12 * d), (int) (12 * d));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        TextView title = new TextView(this);
        title.setText("AREZ  \u2022  made by ares.b");
        title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        title.setTextColor(Ui.ACCENT);
        title.setTextSize(14);
        title.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button min = new Button(this);
        min.setText("\u2013");
        Button close = new Button(this);
        close.setText("\u2715");
        close.setOnClickListener(v -> stopSelf());
        bar.addView(title);
        bar.addView(min);
        bar.addView(close);
        box.addView(bar);

        ScrollView sv = new ScrollView(this);
        sv.addView(new ToolPanel(this).view());
        box.addView(sv, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, (int) (420 * d)));
        min.setOnClickListener(v -> {
            boolean hide = sv.getVisibility() == View.VISIBLE;
            sv.setVisibility(hide ? View.GONE : View.VISIBLE);
            if (overlay != null) wm.updateViewLayout(overlay, lp);
        });

        lp = new WindowManager.LayoutParams(
                (int) (360 * d), WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.x = (int) (20 * d);
        lp.y = (int) (60 * d);

        bar.setOnTouchListener(new View.OnTouchListener() {
            int sx, sy; float tx, ty;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN: sx = lp.x; sy = lp.y; tx = e.getRawX(); ty = e.getRawY(); return true;
                    case MotionEvent.ACTION_MOVE:
                        lp.x = sx + (int) (e.getRawX() - tx);
                        lp.y = sy + (int) (e.getRawY() - ty);
                        wm.updateViewLayout(overlay, lp);
                        return true;
                }
                return false;
            }
        });

        overlay = box;
        wm.addView(overlay, lp);
    }

    @Override
    public void onDestroy() {
        if (overlay != null) { try { wm.removeView(overlay); } catch (Exception ignored) { } }
        super.onDestroy();
    }
}

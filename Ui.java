package com.aresb.arez;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

/** Shared look for Arez: dark glass cards, neon accent, rounded pills. */
public final class Ui {
    public static final int BG = Color.parseColor("#0A0F1C");
    public static final int BG_OVERLAY = Color.parseColor("#EE0A0F1C");
    public static final int CARD = Color.parseColor("#141C2F");
    public static final int STROKE = Color.parseColor("#26324D");
    public static final int ACCENT = Color.parseColor("#37E8C4");
    public static final int ACCENT2 = Color.parseColor("#7C5CFF");
    public static final int TEXT = Color.parseColor("#E8EEF8");
    public static final int MUTED = Color.parseColor("#8091B0");
    public static final int DANGER = Color.parseColor("#FF5C7A");

    private Ui() { }

    public static int dp(Context c, int v) { return (int) (v * c.getResources().getDisplayMetrics().density); }

    public static GradientDrawable round(int fill, int stroke, int radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        if (stroke != 0) g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static GradientDrawable gradient(Context c, int radiusDp) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{ACCENT2, ACCENT});
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static TextView text(Context c, String s, int sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setPadding(0, dp(c, 3), 0, dp(c, 3));
        return t;
    }

    /** A rounded card with a small glowing title. Add controls to the returned layout. */
    public static LinearLayout card(Context c, LinearLayout parent, String title) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(round(CARD, STROKE, 16, c));
        int p = dp(c, 14);
        card.setPadding(p, dp(c, 10), p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 12);
        card.setLayoutParams(lp);
        TextView h = text(c, title.toUpperCase(), 12, ACCENT, true);
        h.setLetterSpacing(0.15f);
        card.addView(h);
        parent.addView(card);
        return card;
    }

    public static Button pill(Context c, String label, boolean primary, Runnable r) {
        Button b = new Button(c);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextColor(primary ? BG : TEXT);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setStateListAnimator(null);
        b.setBackground(primary ? gradient(c, 22) : round(Color.TRANSPARENT, STROKE, 22, c));
        b.setOnClickListener(v -> r.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 44));
        lp.topMargin = dp(c, 6);
        b.setLayoutParams(lp);
        return b;
    }

    public static EditText input(Context c, String hint, String value, boolean numeric) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setText(value);
        e.setTextColor(TEXT);
        e.setHintTextColor(MUTED);
        e.setTextSize(14);
        e.setSingleLine(true);
        e.setInputType(numeric ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT);
        e.setBackground(round(Color.parseColor("#0E1526"), STROKE, 10, c));
        int p = dp(c, 10);
        e.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, 6);
        e.setLayoutParams(lp);
        return e;
    }

    public static void styleSeek(SeekBar s) {
        s.setProgressTintList(ColorStateList.valueOf(ACCENT));
        s.setThumbTintList(ColorStateList.valueOf(ACCENT));
        s.setProgressBackgroundTintList(ColorStateList.valueOf(STROKE));
    }

    public static TextView chip(Context c, String s) {
        TextView t = text(c, s, 12, ACCENT, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(Color.parseColor("#12263A"), ACCENT, 14, c));
        int h = dp(c, 12), v = dp(c, 6);
        t.setPadding(h, v, h, v);
        return t;
    }
}

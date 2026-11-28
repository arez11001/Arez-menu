package com.aresb.arez;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView state;
    private EditText host, connectPort, pairPort, pairCode;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int pad = Ui.dp(this, 18);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setBackgroundColor(Ui.BG);
        col.setPadding(pad, Ui.dp(this, 28), pad, pad);

        // Header banner
        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setBackground(Ui.gradient(this, 20));
        banner.setPadding(pad, pad, pad, pad);
        TextView title = Ui.text(this, "AREZ", 32, Ui.BG, true);
        title.setLetterSpacing(0.2f);
        banner.addView(title);
        banner.addView(Ui.text(this, "made by ares.b", 13, Ui.BG, true));
        col.addView(banner);

        state = Ui.chip(this, "Not connected");
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.topMargin = Ui.dp(this, 12);
        state.setLayoutParams(sp);
        col.addView(state);

        LinearLayout pair = Ui.card(this, col, "1 \u2022 Pair");
        pair.addView(Ui.text(this, "Developer settings > Wireless debugging > Pair device with pairing code",
                12, Ui.MUTED, false));
        host = Ui.input(this, "Host (default 127.0.0.1)", "127.0.0.1", false);
        pairPort = Ui.input(this, "Pairing port", "", true);
        pairCode = Ui.input(this, "Pairing code (6 digits)", "", true);
        pair.addView(host); pair.addView(pairPort); pair.addView(pairCode);
        pair.addView(Ui.pill(this, "Pair", true, this::doPair));

        LinearLayout conn = Ui.card(this, col, "2 \u2022 Connect");
        connectPort = Ui.input(this, "Connect port (blank = auto-discover)", "", true);
        conn.addView(connectPort);
        conn.addView(Ui.pill(this, "Connect", true, this::doConnect));

        LinearLayout ov = Ui.card(this, col, "3 \u2022 Overlay");
        ov.addView(Ui.pill(this, "Start overlay", true, this::startOverlay));
        ov.addView(Ui.pill(this, "Stop overlay", false,
                () -> stopService(new Intent(this, OverlayService.class))));

        col.addView(new ToolPanel(this).view());

        ScrollView sv = new ScrollView(this);
        sv.setBackgroundColor(Ui.BG);
        sv.addView(col);
        setContentView(sv);
    }

    private void doPair() {
        final String h = host.getText().toString().trim();
        final String pp = pairPort.getText().toString().trim();
        final String code = pairCode.getText().toString().trim();
        if (pp.isEmpty() || code.isEmpty()) { state.setText("Enter the pairing port and code first"); return; }
        state.setText("Pairing...");
        new Thread(() -> {
            String msg;
            try {
                boolean ok = ArezAdb.get(this).pair(h.isEmpty() ? "127.0.0.1" : h, Integer.parseInt(pp), code);
                msg = ok ? "Paired - now press Connect" : "Pairing failed";
            } catch (Throwable t) { msg = "Pairing error: " + t.getMessage(); }
            final String m = msg;
            runOnUiThread(() -> state.setText(m));
        }).start();
    }

    private void doConnect() {
        final String h = host.getText().toString().trim();
        final String cp = connectPort.getText().toString().trim();
        state.setText("Connecting...");
        new Thread(() -> {
            String msg;
            try {
                ArezAdb adb = ArezAdb.get(this);
                boolean ok;
                if (cp.isEmpty()) ok = adb.autoConnect(this, 10000);
                else ok = adb.connect(h.isEmpty() ? "127.0.0.1" : h, Integer.parseInt(cp));
                msg = ok ? "Connected" : "Connection failed";
            } catch (Throwable t) { msg = "Connect error: " + t.getMessage(); }
            final String m = msg;
            runOnUiThread(() -> state.setText(m));
        }).start();
    }

    private void startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            state.setText("Grant the overlay permission first");
            startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())));
            return;
        }
        startService(new Intent(this, OverlayService.class));
    }
}

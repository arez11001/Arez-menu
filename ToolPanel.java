package com.aresb.arez;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import java.util.Locale;

/** The tool list (sliders + buttons). Used inside the main screen and inside the floating overlay. */
public final class ToolPanel {

    private static final int[] HZ_STEPS = {60, 72, 80, 90, 120};

    private final Context ctx;
    private final SharedPreferences prefs;
    private final TextView status;
    private final LinearLayout root;

    public ToolPanel(Context ctx) {
        this.ctx = ctx;
        this.prefs = ctx.getSharedPreferences("arez", Context.MODE_PRIVATE);
        this.root = new LinearLayout(ctx);
        this.root.setOrientation(LinearLayout.VERTICAL);
        this.status = Ui.chip(ctx, "Ready");
        build();
    }

    public View view() { return root; }

    private void build() {
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        status.setLayoutParams(sp);
        root.addView(status);

        // ---- Display ----
        LinearLayout disp = Ui.card(ctx, root, "Display");
        final TextView hzLabel = label("Refresh rate: 90 Hz");
        disp.addView(hzLabel);
        disp.addView(seek(0, HZ_STEPS.length - 1, 3, new Change() {
            public void live(int v) { hzLabel.setText("Refresh rate: " + HZ_STEPS[v] + " Hz"); }
            public void commit(int v) { run("setprop debug.oculus.refreshRate " + HZ_STEPS[v]); }
        }));
        disp.addView(Ui.pill(ctx, "Force 60 Hz", true, () -> run("setprop debug.oculus.refreshRate 60")));

        final TextView fovLabel = label("Foveation level: 0");
        disp.addView(fovLabel);
        disp.addView(seek(0, 4, 0, new Change() {
            public void live(int v) { fovLabel.setText("Foveation level: " + v); }
            public void commit(int v) { run("setprop debug.oculus.foveation.level " + v); }
        }));
        final TextView ipdLabel = label("IPD: 64 mm");
        disp.addView(ipdLabel);
        disp.addView(seek(55, 75, 64, new Change() {
            public void live(int v) { ipdLabel.setText("IPD: " + v + " mm"); }
            public void commit(int v) { run(String.format(Locale.US, "setprop debug.oculus.ipd %.4f", v / 1000f)); }
        }));

        // ---- Prediction (ALVR-style) ----
        LinearLayout pred = Ui.card(ctx, root, "Prediction");
        pred.addView(predSlider("Head prediction", "ms", "predHead", 0, 100, 20,
                "setprop debug.arez.pred.head {v}"));
        pred.addView(predSlider("Controller prediction", "ms", "predCtrl", 0, 100, 20,
                "setprop debug.arez.pred.ctrl {v}"));
        pred.addView(predSlider("Prediction frames", "", "predFrames", 0, 6, 1,
                "setprop debug.arez.pred.frames {v}"));
        pred.addView(text("Commands run when you release a slider. {v} = the slider value. "
                + "Edit them below to match your streaming/tracking setup.", 11, Ui.MUTED));
        for (String[] k : new String[][]{{"predHead", "Head command"}, {"predCtrl", "Controller command"},
                {"predFrames", "Frames command"}}) {
            final String key = k[0];
            final EditText box = Ui.input(ctx, k[1], prefs.getString(key + "Cmd", DEFAULTS(key)), false);
            pred.addView(box);
            box.setOnFocusChangeListener((v, has) -> {
                if (!has) prefs.edit().putString(key + "Cmd", box.getText().toString()).apply();
            });
        }
        pred.addView(Ui.pill(ctx, "Reset prediction", false, () -> run(
                fill("predHead", 20) + "; " + fill("predCtrl", 20) + "; " + fill("predFrames", 1))));

        // ---- Arms ----
        LinearLayout arms = Ui.card(ctx, root, "Arms");
        final TextView reachLabel = label("Arm reach: 0.0 m");
        arms.addView(reachLabel);
        arms.addView(seek(0, 100, 0, new Change() {
            public void live(int v) { reachLabel.setText(String.format(Locale.US, "Arm reach: %.1f m", v / 10f)); }
            public void commit(int v) { run("setprop debug.oculus.headlock.translation.z -" + (v / 10f)); }
        }));
        arms.addView(Ui.pill(ctx, "Long arms ON", true, () -> run("setprop debug.oculus.headlock 1")));
        arms.addView(Ui.pill(ctx, "Long arms OFF", false, () -> run("setprop debug.oculus.headlock 0; "
                + "setprop debug.oculus.headlock.translation.z 0")));

        // ---- Performance ----
        LinearLayout perf = Ui.card(ctx, root, "Performance");
        final TextView cpuLabel = label("CPU level: 4");
        perf.addView(cpuLabel);
        perf.addView(seek(0, 5, 4, new Change() {
            public void live(int v) { cpuLabel.setText("CPU level: " + v); }
            public void commit(int v) { run("setprop debug.oculus.cpuLevel " + v); }
        }));
        final TextView gpuLabel = label("GPU level: 4");
        perf.addView(gpuLabel);
        perf.addView(seek(0, 5, 4, new Change() {
            public void live(int v) { gpuLabel.setText("GPU level: " + v); }
            public void commit(int v) { run("setprop debug.oculus.gpuLevel " + v); }
        }));

        // ---- Utilities ----
        LinearLayout util = Ui.card(ctx, root, "Utilities");
        util.addView(Ui.pill(ctx, "Pause guardian", false, () -> run("setprop debug.oculus.guardian_pause 1")));
        util.addView(Ui.pill(ctx, "Resume guardian", false, () -> run("setprop debug.oculus.guardian_pause 0")));
        util.addView(Ui.pill(ctx, "Disable proximity sensor", false,
                () -> run("am broadcast -a com.oculus.vrpowermanager.prox_close")));
        util.addView(Ui.pill(ctx, "Enable proximity sensor", false,
                () -> run("am broadcast -a com.oculus.vrpowermanager.automation_disable")));
        util.addView(Ui.pill(ctx, "Wi-Fi off", false, () -> run("svc wifi disable")));
        util.addView(Ui.pill(ctx, "Wi-Fi on", false, () -> run("svc wifi enable")));
        util.addView(Ui.pill(ctx, "Battery info", false, () -> run("dumpsys battery")));

        // ---- App control ----
        LinearLayout app = Ui.card(ctx, root, "App control");
        final EditText pkg = Ui.input(ctx, "Package name", prefs.getString("pkg", ""), false);
        app.addView(pkg);
        app.addView(Ui.pill(ctx, "Force-stop", false, () -> {
            save(pkg);
            run("am force-stop " + pkg.getText().toString().trim());
        }));
        app.addView(Ui.pill(ctx, "Restart", true, () -> {
            save(pkg);
            String p = pkg.getText().toString().trim();
            run("am force-stop " + p + "; sleep 1; monkey -p " + p + " -c android.intent.category.LAUNCHER 1");
        }));

        // ---- Shell ----
        LinearLayout sh = Ui.card(ctx, root, "Shell");
        final EditText cmd = Ui.input(ctx, "e.g. getprop debug.oculus.refreshRate", "", false);
        sh.addView(cmd);
        sh.addView(Ui.pill(ctx, "Run", true, () -> run(cmd.getText().toString())));

        // ---- Reset ----
        LinearLayout rs = Ui.card(ctx, root, "Reset");
        Button reset = Ui.pill(ctx, "Reset all tweaks", false, () -> run(
                "setprop debug.oculus.headlock 0; setprop debug.oculus.headlock.translation.z 0; "
              + "setprop debug.oculus.ipd 0.0640; setprop debug.oculus.foveation.level 0; "
              + "setprop debug.oculus.guardian_pause 0; setprop debug.oculus.refreshRate 90"));
        reset.setTextColor(Ui.DANGER);
        rs.addView(reset);

        TextView foot = text("Arez  \u2022  made by ares.b", 12, Ui.MUTED);
        foot.setGravity(Gravity.CENTER);
        root.addView(foot);
    }

    private String DEFAULTS(String key) {
        switch (key) {
            case "predHead": return "setprop debug.arez.pred.head {v}";
            case "predCtrl": return "setprop debug.arez.pred.ctrl {v}";
            default: return "setprop debug.arez.pred.frames {v}";
        }
    }

    private String fill(String key, int v) {
        return prefs.getString(key + "Cmd", DEFAULTS(key)).replace("{v}", String.valueOf(v));
    }

    private View predSlider(String title, String unit, String key, int min, int max, int def, String ignored) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(LinearLayout.VERTICAL);
        int start = prefs.getInt(key, def);
        final String u = unit.isEmpty() ? "" : " " + unit;
        final TextView l = label(title + ": " + start + u);
        box.addView(l);
        box.addView(seek(min, max, start, new Change() {
            public void live(int v) { l.setText(title + ": " + v + u); }
            public void commit(int v) {
                prefs.edit().putInt(key, v).apply();
                run(fill(key, v));
            }
        }));
        return box;
    }

    private void save(EditText pkg) { prefs.edit().putString("pkg", pkg.getText().toString().trim()).apply(); }

    private void run(String cmd) {
        status.setText("Running...");
        Runner.exec(ctx, cmd, status);
    }

    // ---------- small helpers ----------
    private interface Change { void live(int v); void commit(int v); }

    private TextView label(String s) { return text(s, 14, Ui.TEXT); }

    private TextView text(String s, int sp, int color) { return Ui.text(ctx, s, sp, color, false); }

    private SeekBar seek(int min, int max, int initial, Change ch) {
        SeekBar s = new SeekBar(ctx);
        s.setMax(max - min);
        s.setProgress(initial - min);
        Ui.styleSeek(s);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar sb, int p, boolean user) { ch.live(p + min); }
            public void onStartTrackingTouch(SeekBar sb) { }
            public void onStopTrackingTouch(SeekBar sb) { ch.commit(sb.getProgress() + min); }
        });
        return s;
    }
}

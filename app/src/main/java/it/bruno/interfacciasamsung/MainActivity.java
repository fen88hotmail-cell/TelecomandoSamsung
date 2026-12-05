
package it.bruno.interfacciasamsung;

import android.app.Activity;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private static final int CARRIER_HZ = 38000;

    private ConsumerIrManager ir;
    private TextView status;
    private boolean emitterAvailable;

    private final Handler repeatHandler =
            new Handler(Looper.getMainLooper());

    private final String[][] commands = {
        {"POWER", "E0E040BF"},
        {"MUTE", "E0E0F00F"},
        {"SOURCE / INPUT", "E0E0807F"},
        {"VOL +", "E0E0E01F"},
        {"VOL −", "E0E0D02F"},
        {"CH +", "E0E048B7"},
        {"CH −", "E0E008F7"},
        {"SU", "E0E006F9"},
        {"GIÙ", "E0E08679"},
        {"SINISTRA", "E0E0A659"},
        {"DESTRA", "E0E046B9"},
        {"OK", "E0E016E9"},
        {"BACK", "E0E01AE5"},
        {"MENU", "E0E058A7"}
    };

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        getWindow().setStatusBarColor(
                Color.rgb(221, 246, 255));
        getWindow().setNavigationBarColor(
                Color.rgb(221, 246, 255));

        ir = (ConsumerIrManager)
                getSystemService(CONSUMER_IR_SERVICE);

        emitterAvailable =
                ir != null && ir.hasIrEmitter();

        buildUi();
        refreshStatus();
    }

    private void buildUi() {

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(18), dp(18), dp(24));

        page.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{
                    0xFFE9FAFF,
                    0xFFD4F0FF,
                    0xFFF9FDFF
                }));

        scroll.addView(page);

        TextView title = new TextView(this);
        title.setText("interfacciaSamsung");
        title.setTextColor(0xFF075985);
        title.setTextSize(25);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(8), 0, dp(2));
        page.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText(
                "TELECOMANDO A INFRAROSSI  •  SAMSUNG");
        subtitle.setTextColor(0xFF3986A8);
        subtitle.setTextSize(11);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dp(12));
        page.addView(subtitle);

        status = new TextView(this);
        status.setTextColor(0xFF14536D);
        status.setTextSize(12);
        status.setGravity(Gravity.CENTER);
        status.setPadding(
                dp(12), dp(10), dp(12), dp(10));
        status.setBackground(panel());

        page.addView(status, matchWrap());

        addSection(page, "COMANDI PRINCIPALI");

        addGrid(page, new String[][]{
            {"POWER", "E0E040BF"},
            {"MUTE", "E0E0F00F"},
            {"SOURCE / INPUT", "E0E0807F"}
        }, 3);

        addSection(page, "VOLUME  •  CANALI");

        addGrid(page, new String[][]{
            {"VOL +", "E0E0E01F"},
            {"VOL −", "E0E0D02F"},
            {"CH +", "E0E048B7"},
            {"CH −", "E0E008F7"}
        }, 2);

        addSection(page, "NAVIGAZIONE");
        addNav(page);

        addSection(page, "MENU");

        addGrid(page, new String[][]{
            {"BACK", "E0E01AE5"},
            {"MENU", "E0E058A7"}
        }, 2);

        TextView foot = new TextView(this);
        foot.setText(
                "Punta la parte superiore del telefono verso il televisore.\n" +
                "I codici sono preliminari: verifica ogni tasto sulla tua TV."
        );
        foot.setTextColor(0xFF47788C);
        foot.setTextSize(11);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(dp(8), dp(18), dp(8), 0);
        page.addView(foot);

        setContentView(scroll);
    }

    private void addNav(LinearLayout page) {

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.VERTICAL);
        nav.setGravity(Gravity.CENTER);

        nav.addView(
                makeButton("▲", "E0E006F9"),
                buttonParams(94, 52));

        LinearLayout mid = new LinearLayout(this);
        mid.setGravity(Gravity.CENTER);

        mid.addView(
                makeButton("◀", "E0E0A659"),
                buttonParams(82, 54));

        mid.addView(
                makeButton("OK", "E0E016E9"),
                buttonParams(94, 58));

        mid.addView(
                makeButton("▶", "E0E046B9"),
                buttonParams(82, 54));

        nav.addView(mid);

        nav.addView(
                makeButton("▼", "E0E08679"),
                buttonParams(94, 52));

        page.addView(nav);
    }

    private void addGrid(
            LinearLayout page,
            String[][] items,
            int columns) {

        LinearLayout row = null;

        for (int i = 0; i < items.length; i++) {

            if (i % columns == 0) {
                row = new LinearLayout(this);
                row.setGravity(Gravity.CENTER);
                page.addView(row);
            }

            Button b = makeButton(
                    items[i][0],
                    items[i][1]);

            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(
                            0, dp(54), 1f);

            p.setMargins(
                    dp(4), dp(4), dp(4), dp(4));

            row.addView(b, p);
        }
    }

    private void addSection(
            LinearLayout page,
            String text) {

        TextView label = new TextView(this);
        label.setText(text);
        label.setTextColor(0xFF237A9B);
        label.setTextSize(12);
        label.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD);

        label.setPadding(
                dp(4), dp(18), dp(4), dp(5));

        page.addView(label);
    }

    private Button makeButton(
            String label,
            String code) {

        Button b = new Button(this);

        b.setText(label);
        b.setTextSize(
                label.length() > 8 ? 11 : 14);

        b.setAllCaps(false);
        b.setTextColor(0xFF075477);

        b.setTypeface(
                Typeface.DEFAULT,
                Typeface.BOLD);

        b.setBackground(buttonDrawable());
        b.setPadding(dp(3), 0, dp(3), 0);
        b.setElevation(dp(4));

        final Runnable[] repeatTask =
                new Runnable[1];

        b.setOnTouchListener((v, event) -> {

            if (event.getAction()
                    == MotionEvent.ACTION_DOWN) {

                send(code, label);

                repeatTask[0] = new Runnable() {
                    @Override
                    public void run() {
                        send(code, label);
                        repeatHandler.postDelayed(
                                this, 130);
                    }
                };

                repeatHandler.postDelayed(
                        repeatTask[0], 500);

                return true;

            } else if (
                    event.getAction()
                            == MotionEvent.ACTION_UP
                    || event.getAction()
                            == MotionEvent.ACTION_CANCEL) {

                if (repeatTask[0] != null) {
                    repeatHandler.removeCallbacks(
                            repeatTask[0]);
                }

                return true;
            }

            return true;
        });

        return b;
    }

    private void send(
            String hex,
            String label) {

        if (!emitterAvailable) {
            toast("Trasmettitore IR non rilevato dal sistema Android.");
            return;
        }

        try {

            if (!supportsCarrier(CARRIER_HZ)) {
                toast("Il trasmettitore non dichiara il supporto a 38 kHz.");
                return;
            }

            int[] pattern = samsung32(hex);

            ir.transmit(CARRIER_HZ, pattern);

            status.setText(
                    "IR inviato: " + label +
                    "  •  38 kHz  •  " + hex);

        } catch (SecurityException e) {

            toast("Permesso TRANSMIT_IR negato dal sistema.");

        } catch (RuntimeException e) {

            toast("Errore IR: " + e.getMessage());
        }
    }

    private boolean supportsCarrier(int hz) {

        ConsumerIrManager.CarrierFrequencyRange[] ranges =
                ir.getCarrierFrequencies();

        if (ranges == null || ranges.length == 0) {
            return true;
        }

        for (ConsumerIrManager.CarrierFrequencyRange r
                : ranges) {

            if (hz >= r.getMinFrequency()
                    && hz <= r.getMaxFrequency()) {
                return true;
            }
        }

        return false;
    }

    // Samsung 32-bit:
    // byte in ordine MSB, bit LSB-first in ogni byte.
    // Frequenza portante: 38 kHz.

    private int[] samsung32(String hex) {

        long value = Long.parseLong(hex, 16);

        List<Integer> p = new ArrayList<>();

        p.add(4500);
        p.add(4500);

        for (int byteIndex = 0;
                byteIndex < 4;
                byteIndex++) {

            int b = (int) (
                    (value >>> (24 - byteIndex * 8))
                    & 0xFF);

            for (int bit = 0; bit < 8; bit++) {

                p.add(560);

                p.add(
                        ((b >>> bit) & 1) == 1
                                ? 1690
                                : 560);
            }
        }

        p.add(560);

        int[] out = new int[p.size()];

        for (int i = 0; i < p.size(); i++) {
            out[i] = p.get(i);
        }

        return out;
    }

    private void refreshStatus() {

        if (!emitterAvailable) {

            status.setText(
                    "IR NON RILEVATO  •  controlla il dispositivo / firmware");

        } else {

            StringBuilder s =
                    new StringBuilder(
                            "TRASMETTITORE IR RILEVATO  •  ");

            ConsumerIrManager.CarrierFrequencyRange[] ranges =
                    ir.getCarrierFrequencies();

            if (ranges == null || ranges.length == 0) {

                s.append("frequenze non dichiarate");

            } else {

                s.append("frequenze: ");

                for (int i = 0; i < ranges.length; i++) {

                    if (i > 0) {
                        s.append(", ");
                    }

                    s.append(
                            ranges[i].getMinFrequency())
                            .append("–")
                            .append(
                                    ranges[i].getMaxFrequency())
                            .append(" Hz");
                }
            }

            status.setText(s.toString());
        }
    }

    private GradientDrawable buttonDrawable() {

        GradientDrawable d =
                new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{
                            0xFFEFFFFF,
                            0xFFD4F1FF
                        });

        d.setCornerRadius(dp(18));
        d.setStroke(dp(1), 0xFF8DD2EF);

        return d;
    }

    private GradientDrawable panel() {

        GradientDrawable d =
                new GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        new int[]{
                            0xFFEFFFFF,
                            0xFFD4F1FF
                        });

        d.setCornerRadius(dp(16));
        d.setStroke(dp(1), 0xFFB5E4F6);

        return d;
    }

    private LinearLayout.LayoutParams buttonParams(
            int w, int h) {

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(
                        dp(w), dp(h));

        p.setMargins(
                dp(4), dp(3), dp(4), dp(3));

        return p;
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private int dp(float v) {
        return (int) (
                v * getResources()
                        .getDisplayMetrics().density
                        + 0.5f);
    }

    private void toast(String s) {
        Toast.makeText(
                this,
                s,
                Toast.LENGTH_LONG).show();
    }
                                    }

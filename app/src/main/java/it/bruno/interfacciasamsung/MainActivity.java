
package it.bruno.interfacciasamsung;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.hardware.ConsumerIrManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private ConsumerIrManager ir;
    private TextView status;
    private boolean emitterAvailable = false;

    private static final int CARRIER = 38000;

    private final int COLOR_BACKGROUND = Color.rgb(235, 244, 250);
    private final int COLOR_PANEL = Color.WHITE;
    private final int COLOR_BUTTON = Color.rgb(225, 239, 248);
    private final int COLOR_TEXT = Color.rgb(30, 55, 75);
    private final int COLOR_ACCENT = Color.rgb(35, 115, 170);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ir = (ConsumerIrManager) getSystemService(
                Context.CONSUMER_IR_SERVICE
        );

        emitterAvailable = ir != null && ir.hasIrEmitter();

        createInterface();
        refreshStatus();
    }

    private void createInterface() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(COLOR_BACKGROUND);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(24), dp(18), dp(24));

        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("SAMSUNG AI REMOTE");
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(COLOR_TEXT);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Telecomando a infrarossi");
        subtitle.setTextSize(14);
        subtitle.setTextColor(Color.GRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(5), 0, dp(20));
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextSize(13);
        status.setTextColor(COLOR_TEXT);
        status.setGravity(Gravity.CENTER);
        status.setPadding(dp(12), dp(14), dp(12), dp(14));
        status.setBackground(background(
                COLOR_PANEL, 18, Color.TRANSPARENT
        ));

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(
                        -1, -2
                );

        statusParams.bottomMargin = dp(20);
        root.addView(status, statusParams);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(12), dp(16), dp(12), dp(16));
        panel.setBackground(background(
                COLOR_PANEL, 24, Color.TRANSPARENT
        ));

        root.addView(panel);

        addButton(panel, "POWER", "E0E040BF", COLOR_ACCENT);

        addRow(panel,
                new String[]{"SOURCE", "MUTE"},
                new String[]{"E0E0807F", "E0E0F00F"}
        );

        addRow(panel,
                new String[]{"VOL +", "CH +"},
                new String[]{"E0E0E01F", "E0E048B7"}
        );

        addRow(panel,
                new String[]{"VOL −", "CH −"},
                new String[]{"E0E0D02F", "E0E008F7"}
        );

        addButton(panel, "MENU", "E0E058A7", COLOR_BUTTON);

        addRow(panel,
                new String[]{"SU", "▲"},
                new String[]{"E0E006F9", "E0E006F9"}
        );

        addRow(panel,
                new String[]{"◀", "OK", "▶"},
                new String[]{"E0E0A659", "E0E016E9", "E0E046B9"}
        );

        addButton(panel, "GIÙ", "E0E08679", COLOR_BUTTON);

        addButton(panel, "BACK", "E0E01AE5", COLOR_BUTTON);

        TextView footer = new TextView(this);
        footer.setText(
                "Samsung TV · Infrarossi 38 kHz\n" +
                "Protocollo Samsung 32 bit"
        );
        footer.setGravity(Gravity.CENTER);
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(12);
        footer.setPadding(0, dp(22), 0, dp(8));
        root.addView(footer);

        setContentView(scroll);
    }

    private void addRow(
            LinearLayout parent,
            String[] labels,
            String[] codes
    ) {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams rowParams =
                new LinearLayout.LayoutParams(-1, -2);

        rowParams.topMargin = dp(5);
        rowParams.bottomMargin = dp(5);

        parent.addView(row, rowParams);

        for (int i = 0; i < labels.length; i++) {

            final String code = codes[i];

            Button button = createButton(
                    labels[i], COLOR_BUTTON
            );

            button.setOnClickListener(v -> sendSamsung(code));

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                            0, dp(58), 1
                    );

            params.setMargins(dp(4), dp(3), dp(4), dp(3));

            row.addView(button, params);
        }
    }

    private void addButton(
            LinearLayout parent,
            String label,
            String code,
            int color
    ) {

        Button button = createButton(label, color);

        button.setOnClickListener(v -> sendSamsung(code));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -1, dp(58)
                );

        params.setMargins(dp(4), dp(5), dp(4), dp(5));

        parent.addView(button, params);
    }

    private Button createButton(String label, int color) {

        Button button = new Button(this);

        button.setText(label);
        button.setTextColor(COLOR_TEXT);
        button.setTextSize(15);
        button.setTypeface(null, Typeface.BOLD);
        button.setAllCaps(false);
        button.setBackground(background(
                color, 18, Color.rgb(215, 228, 238)
        ));

        return button;
    }

    private GradientDrawable background(
            int color,
            int radius,
            int strokeColor
    ) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), strokeColor);

        return drawable;
    }

    private void sendSamsung(String hex) {

        if (!emitterAvailable) {
            Toast.makeText(
                    this,
                    "Trasmettitore IR non disponibile",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        try {

            if (!supportsCarrier(CARRIER)) {
                status.setText(
                        "Frequenza IR 38 kHz non supportata"
                );
                return;
            }

            long command = Long.parseLong(hex, 16);

            int[] frame = samsung32(command);

            int[] pattern = repeatFrames(frame, 3);

            ir.transmit(CARRIER, pattern);

            status.setText(
                    "IR inviato: " + hex +
                    "\n38 kHz · 3 trasmissioni"
            );

        } catch (SecurityException e) {

            status.setText("Permesso IR mancante");

        } catch (Exception e) {

            status.setText(
                    "Errore IR: " + e.getMessage()
            );
        }
    }

    /*
     * Protocollo Samsung a 32 bit.
     * Trasmissione dei bit dal meno significativo
     * al più significativo.
     */

    private int[] samsung32(long data) {

        int[] pattern = new int[67];

        int index = 0;

        // Header
        pattern[index++] = 4500;
        pattern[index++] = 4500;

        // 32 bit
        for (int bit = 0; bit < 32; bit++) {

            pattern[index++] = 560;

            if (((data >> bit) & 1L) == 1L) {
                pattern[index++] = 1690;
            } else {
                pattern[index++] = 560;
            }
        }

        // Mark finale
        pattern[index] = 560;

        return pattern;
    }

    /*
     * Ripete tre frame completi.
     * Inserisce una pausa di 40 ms tra i frame.
     */

    private int[] repeatFrames(int[] frame, int repetitions) {

        int gap = 40000;

        int[] result = new int[
                frame.length * repetitions + repetitions - 1
        ];

        int position = 0;

        for (int r = 0; r < repetitions; r++) {

            for (int duration : frame) {
                result[position++] = duration;
            }

            if (r < repetitions - 1) {
                result[position++] = gap;
            }
        }

        return result;
    }

    private boolean supportsCarrier(int frequency) {

        if (ir == null) {
            return false;
        }

        try {

            ConsumerIrManager.CarrierFrequencyRange[] ranges =
                    ir.getCarrierFrequencies();

            if (ranges == null || ranges.length == 0) {
                return true;
            }

            for (ConsumerIrManager.CarrierFrequencyRange range : ranges) {

                if (frequency >= range.getMinFrequency()
                        && frequency <= range.getMaxFrequency()) {
                    return true;
                }
            }

        } catch (Exception ignored) {
            return true;
        }

        return false;
    }

    private void refreshStatus() {

        if (emitterAvailable) {

            status.setText(
                    "TRASMETTITORE IR RILEVATO\n" +
                    "Pronto per Samsung TV"
            );

        } else {

            status.setText(
                    "TRASMETTITORE IR NON RILEVATO"
            );
        }
    }

    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics().density + 0.5f
        );
    }
                              }

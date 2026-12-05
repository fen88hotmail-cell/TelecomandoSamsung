
package it.bruno.interfacciasamsung;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.widget.*;
import android.view.Gravity;
import android.view.ViewGroup;
import android.graphics.Color;
import android.graphics.Typeface;
import java.util.ArrayList;

public class MainActivity extends Activity {

    private ConsumerIrManager ir;
    private TextView status;

    private static final int CARRIER = 38000;

    private final String[][] commands = {
        {"POWER", "E0E040BF"},
        {"MUTE", "E0E0F00F"},
        {"SOURCE", "E0E0807F"},
        {"VOL +", "E0E0E01F"},
        {"VOL -", "E0E0D02F"},
        {"CH +", "E0E048B7"},
        {"CH -", "E0E008F7"},
        {"SU", "E0E006F9"},
        {"GIÙ", "E0E08679"},
        {"SINISTRA", "E0E0A659"},
        {"OK", "E0E016E9"},
        {"DESTRA", "E0E046B9"},
        {"BACK", "E0E01AE5"},
        {"MENU", "E0E058A7"}
    };

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ir = (ConsumerIrManager)
            getSystemService(Context.CONSUMER_IR_SERVICE);

        createInterface();
    }

    private void createInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 28, 24, 24);
        root.setBackgroundColor(Color.rgb(20, 24, 34));

        TextView title = new TextView(this);
        title.setText("interfacciaSamsung");
        title.setTextSize(25);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Telecomando IR Samsung");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        status = new TextView(this);
        status.setTextSize(14);
        status.setTextColor(Color.rgb(100, 220, 160));
        status.setGravity(Gravity.CENTER);
        status.setPadding(8, 24, 8, 24);
        status.setText("Pronto");
        root.addView(status);

        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(3);

        for (String[] command : commands) {

            Button button = new Button(this);
            button.setText(command[0]);
            button.setAllCaps(false);

            GridLayout.LayoutParams params =
                new GridLayout.LayoutParams();

            params.width = 0;
            params.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            params.columnSpec =
                GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(5, 5, 5, 5);

            grid.addView(button, params);

            button.setOnClickListener(v ->
                sendSamsung(command[0], command[1]));
        }

        root.addView(grid);
        setContentView(root);

        if (ir == null || !ir.hasIrEmitter()) {
            status.setText("Emettitore IR non trovato");
        } else {
            status.setText("IR disponibile · 38 kHz");
        }
    }

    private void sendSamsung(String name, String hex) {

        if (ir == null || !ir.hasIrEmitter()) {
            status.setText("Emettitore IR non disponibile");
            return;
        }

        try {
            long data = Long.parseLong(hex, 16);

            int[] frame = samsung32(data);
            int[] pattern = repeatFrames(frame, 2);

            ir.transmit(CARRIER, pattern);

            status.setText(
                "Comando: " + name +
                "\nCodice: " + hex +
                "\nSamsung32 · 38 kHz"
            );

        } catch (Exception e) {
            status.setText("Errore IR: " + e.getMessage());
        }
    }

    private int[] samsung32(long data) {

        ArrayList<Integer> values = new ArrayList<>();

        values.add(4500);
        values.add(4500);

        // CORRETTO: invio dei 32 bit in ordine LSB-first.
        for (int bit = 0; bit < 32; bit++) {

            values.add(560);

            if (((data >> bit) & 1L) == 1L) {
                values.add(1690);
            } else {
                values.add(560);
            }
        }

        values.add(560);

        return toArray(values);
    }

    private int[] repeatFrames(int[] frame, int repetitions) {

        ArrayList<Integer> values = new ArrayList<>();

        int duration = 0;
        for (int v : frame) duration += v;

        // Periodo totale tra gli inizi dei frame: 110 ms.
        int gap = Math.max(1000, 110000 - duration);

        for (int r = 0; r < repetitions; r++) {

            for (int v : frame) {
                values.add(v);
            }

            if (r < repetitions - 1) {
                values.add(gap);
            }
        }

        return toArray(values);
    }

    private int[] toArray(ArrayList<Integer> values) {

        int[] result = new int[values.size()];

        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }

        return result;
    }
}

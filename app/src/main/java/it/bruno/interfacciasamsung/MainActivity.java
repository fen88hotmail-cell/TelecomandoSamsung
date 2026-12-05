
package it.bruno.interfacciasamsung;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.view.ViewGroup;
import android.graphics.Color;
import android.graphics.Typeface;
import android.widget.GridLayout;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private ConsumerIrManager ir;
    private TextView status;

    private static final int CARRIER = 38000;

    // Comandi verificati per Samsung AA59-00741A
    private final String[][] commands = {
        {"POWER", "40BF"},
        {"MUTE", "F00F"},
        {"SOURCE", "807F"},
        {"VOL +", "E01F"},
        {"VOL -", "D02F"},
        {"CH +", "48B7"},
        {"CH -", "08F7"},
        {"SU", "06F9"},
        {"GIÙ", "8679"},
        {"SINISTRA", "A659"},
        {"OK", "16E9"},
        {"DESTRA", "46B9"},
        {"BACK", "1AE5"},
        {"MENU", "58A7"}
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
        subtitle.setTextSize(14);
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
            button.setTextSize(15);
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

    private void sendSamsung(String name, String commandHex) {

        if (ir == null || !ir.hasIrEmitter()) {
            status.setText("Emettitore IR non disponibile");
            return;
        }

        try {

            int command = Integer.parseInt(commandHex, 16);

            int[] frame = samsungFrame(command);
            int[] pattern = repeatFrames(frame, 2);

            ir.transmit(CARRIER, pattern);

            status.setText(
                "Comando: " + name +
                "\nCodice: E0E0" + commandHex +
                "\nSamsung32 · 38 kHz"
            );

        } catch (Exception e) {
            status.setText("Errore IR: " + e.getMessage());
        }
    }

    private int[] samsungFrame(int command) {

        ArrayList<Integer> values = new ArrayList<>();

        // Header originale Samsung
        values.add(4565);
        values.add(4509);

        // Prefisso E0E0 e comando a 16 bit
        int[] bytes = {
            0xE0,
            0xE0,
            (command >> 8) & 0xFF,
            command & 0xFF
        };

        // Trasmissione LSB-first per ogni byte
        for (int currentByte : bytes) {

            for (int bit = 0; bit < 8; bit++) {

                values.add(570);

                if (((currentByte >> bit) & 1) == 1) {
                    values.add(1677);
                } else {
                    values.add(553);
                }
            }
        }

        // Impulso finale
        values.add(570);

        return toArray(values);
    }

    private int[] repeatFrames(int[] frame, int repetitions) {

        ArrayList<Integer> values = new ArrayList<>();

        for (int r = 0; r < repetitions; r++) {

            for (int duration : frame) {
                values.add(duration);
            }

            // Spazio tra due frame Samsung
            if (r < repetitions - 1) {
                values.add(108301);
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


package it.bruno.interfacciasamsung;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.ViewGroup;
import android.widget.GridLayout;

import java.util.ArrayList;

public class MainActivity extends Activity {

    private ConsumerIrManager ir;
    private TextView status;

    private static final int CARRIER = 38000;

    private final String[][] commands = {
        {"POWER", "07F840BF"},
        {"MUTE", "07F8F00F"},
        {"SOURCE", "07F8807F"},
        {"VOL +", "07F8E01F"},
        {"VOL -", "07F8D02F"},
        {"CH +", "07F848B7"},
        {"CH -", "07F808F7"},
        {"SU", "07F806F9"},
        {"GIÙ", "07F88679"},
        {"SINISTRA", "07F8A659"},
        {"OK", "07F816E9"},
        {"DESTRA", "07F846B9"},
        {"BACK", "07F81AE5"},
        {"MENU", "07F858A7"}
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
        grid.setAlignmentMode(GridLayout.ALIGN_BOUNDS);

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
            status.setText("ATTENZIONE: emettitore IR non trovato");
        } else {
            status.setText("Emettitore IR disponibile · 38 kHz");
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
            int[] pattern = repeatFrames(frame, 3);

            ir.transmit(CARRIER, pattern);

            status.setText(
                    "IR inviato: " + name +
                    "\nCodice: " + hex +
                    "\n38 kHz · 3 trasmissioni"
            );

        } catch (Exception e) {

            status.setText("Errore IR: " + e.getMessage());

        }
    }

    private int[] samsung32(long data) {

        ArrayList<Integer> values = new ArrayList<>();

        // Header Samsung
        values.add(4500);
        values.add(4500);

        // Quattro byte, dal primo trasmesso all'ultimo.
        // Bit meno significativo prima in ogni byte.
        for (int byteIndex = 3; byteIndex >= 0; byteIndex--) {

            int currentByte =
                    (int) ((data >> (byteIndex * 8)) & 0xFF);

            for (int bit = 0; bit < 8; bit++) {

                values.add(560);

                if (((currentByte >> bit) & 1) == 1) {
                    values.add(1690);
                } else {
                    values.add(560);
                }
            }
        }

        values.add(560);

        int[] result = new int[values.size()];

        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }

        return result;
    }

    private int[] repeatFrames(int[] frame, int repetitions) {

        ArrayList<Integer> values = new ArrayList<>();

        for (int r = 0; r < repetitions; r++) {

            for (int duration : frame) {
                values.add(duration);
            }

            if (r < repetitions - 1) {
                values.add(40000);
            }
        }

        int[] result = new int[values.size()];

        for (int i = 0; i < values.size(); i++) {
            result[i] = values.get(i);
        }

        return result;
    }
}

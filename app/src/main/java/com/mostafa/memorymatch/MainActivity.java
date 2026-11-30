package com.mostafa.memorymatch;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final String[] icons = {"\uD83D\uDC36", "\uD83D\uDC31", "\uD83D\uDC2D", "\uD83D\uDC30", "\uD83E\uDD8A", "\uD83D\uDC3B", "\uD83D\uDC3C", "\uD83D\uDC38"};
    final Button[] cells = new Button[16];
    final String[] vals = new String[16];
    final boolean[] matched = new boolean[16];
    int first = -1, moves = 0, found = 0;
    boolean busy = false;
    TextView status;
    SharedPreferences sp;
    Handler handler = new Handler();

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Memory Match", "لعبة الذاكرة"));
        sp = getSharedPreferences("m", MODE_PRIVATE);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        root.addView(status);
        for (int r = 0; r < 4; r++) {
            LinearLayout row = new LinearLayout(this);
            for (int c = 0; c < 4; c++) {
                final int idx = r * 4 + c;
                Button bt = new Button(this);
                bt.setTextSize(30);
                bt.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { flip(idx); } });
                cells[idx] = bt;
                row.addView(bt, new LinearLayout.LayoutParams(0, dp(80), 1));
            }
            root.addView(row);
        }
        Button again = new Button(this);
        again.setText(t("New game", "لعبة جديدة"));
        again.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { newGame(); } });
        root.addView(again);
        setContentView(root);
        newGame();
    }

    void newGame() {
        handler.removeCallbacksAndMessages(null);
        List<String> l = new ArrayList<String>();
        for (String s : icons) { l.add(s); l.add(s); }
        Collections.shuffle(l);
        for (int i = 0; i < 16; i++) {
            vals[i] = l.get(i);
            matched[i] = false;
            cells[i].setText("?");
            cells[i].setEnabled(true);
        }
        first = -1; moves = 0; found = 0; busy = false;
        updateStatus();
    }

    void updateStatus() {
        int best = sp.getInt("best", 0);
        status.setText(t("Moves: ", "الحركات: ") + moves + (best > 0 ? "   |   " + t("Best: ", "الأفضل: ") + best : ""));
    }

    void flip(final int i) {
        if (busy || matched[i] || i == first) return;
        cells[i].setText(vals[i]);
        if (first < 0) { first = i; return; }
        moves++;
        final int a = first;
        first = -1;
        if (vals[a].equals(vals[i])) {
            matched[a] = true; matched[i] = true;
            cells[a].setEnabled(false); cells[i].setEnabled(false);
            found++;
            if (found == 8) {
                int best = sp.getInt("best", 0);
                String msg = t("You won in ", "كسبت في ") + moves + t(" moves!", " حركة!");
                if (best == 0 || moves < best) { sp.edit().putInt("best", moves).apply(); msg += t(" New best!", " رقم قياسي جديد!"); }
                Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
            }
            updateStatus();
        } else {
            busy = true;
            updateStatus();
            handler.postDelayed(new Runnable() {
                public void run() {
                    cells[a].setText("?");
                    cells[i].setText("?");
                    busy = false;
                }
            }, 800);
        }
    }
}

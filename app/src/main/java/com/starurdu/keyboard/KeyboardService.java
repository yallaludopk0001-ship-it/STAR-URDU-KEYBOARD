package com.starurdu.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;

public class KeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private boolean englishMode = false;
    private boolean symbolsMode = false;
    private boolean shiftMode = false;

    private final String[][] urduRows = {
        {"خ","ح","ج","چ","ث","ت","ٹ","ب","پ","ا"},
        {"ص","ش","س","ژ","ز","ڑ","ر","ذ","ڈ","د"},
        {"ل","گ","ک","ق","ف","غ","ع","ظ","ط","ض"},
        {"ء","ئ","ی","ہ","ھ","ة","و","ن","م","ں"}
    };

    private final String[][] englishRows = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    private final String[][] symbolRows = {
        {"1","2","3","4","5","6","7","8","9","0"},
        {"@","#","$","%","&","-","+","(",")","/"},
        {"*","\"","' ",":",";","!","?","="}
    };

    @Override
    public View onCreateInputView() {
        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(3, 5, 3, 5);
        keyboard.setBackgroundColor(Color.rgb(30, 33, 36));
        createKeyboard();
        return keyboard;
    }

    private void createKeyboard() {
        keyboard.removeAllViews();
        addToolbar();

        String[][] rows = symbolsMode ? symbolRows : (englishMode ? englishRows : urduRows);
        for (int r = 0; r < rows.length; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

            for (int c = 0; c < rows[r].length; c++) {
                final String value = rows[r][c].trim();
                String hint = (!symbolsMode && englishMode && r == 0)
                        ? String.valueOf((c + 1) % 10) : "";
                Button key = makeKey(value, hint, false);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), 1f);
                lp.setMargins(dp(2), dp(3), dp(2), dp(3));
                row.addView(key, lp);
            }
            keyboard.addView(row);
        }
        addBottomRow();
    }

    private void addToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setPadding(dp(5), 0, dp(5), dp(2));

        String[] tools = {"☷", "▣", "GIF", "⚙", "⋯"};
        for (String item : tools) {
            TextView tool = new TextView(this);
            tool.setText(item);
            tool.setTextColor(Color.rgb(210, 215, 220));
            tool.setTextSize(item.equals("GIF") ? 14 : 21);
            tool.setGravity(Gravity.CENTER);
            tool.setTypeface(Typeface.DEFAULT_BOLD);
            bar.addView(tool, new LinearLayout.LayoutParams(0, dp(42), 1f));
        }
        keyboard.addView(bar);
    }

    private void addBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        addActionKey(row, symbolsMode ? "ABC" : "?123", 1.15f, () -> {
            symbolsMode = !symbolsMode;
            createKeyboard();
        }, true);

        addActionKey(row, englishMode ? "اردو" : "ABC", 1f, () -> {
            englishMode = !englishMode;
            symbolsMode = false;
            createKeyboard();
        }, true);

        addActionKey(row, englishMode ? "English (US)" : "اردو", 3.8f,
                () -> sendText(" "), false);

        addActionKey(row, englishMode ? "." : "،", 0.8f,
                () -> sendText(englishMode ? "." : "،"), true);

        addActionKey(row, "⌫", 1.15f, () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }, true);

        addActionKey(row, "↵", 1.1f, () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.commitText("\n", 1);
        }, true);

        keyboard.addView(row);
    }

    private void addActionKey(LinearLayout row, String label, float weight,
                              Runnable action, boolean special) {
        Button button = makeKey(label, "", special);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(48), weight);
        lp.setMargins(dp(2), dp(4), dp(2), dp(2));
        row.addView(button, lp);
    }

    private Button makeKey(String label, String hint, boolean special) {
        Button button = new Button(this);
        if (hint.isEmpty()) {
            button.setText(label);
        } else {
            button.setText(label + "\n" + hint);
            button.setTextSize(17);
        }
        button.setTextColor(Color.WHITE);
        button.setTextSize(hint.isEmpty() ? (label.length() > 2 ? 13 : 20) : 17);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT);
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setBackground(keyBackground(special));
        button.setOnClickListener(v -> {
            String value = label;
            if (shiftMode && englishMode && value.length() == 1) {
                value = value.toUpperCase();
                shiftMode = false;
            }
            sendText(value);
        });
        return button;
    }

    private GradientDrawable keyBackground(boolean special) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(special ? Color.rgb(65, 70, 76) : Color.rgb(55, 60, 66));
        shape.setCornerRadius(dp(6));
        shape.setStroke(dp(1), Color.rgb(72, 77, 83));
        return shape;
    }

    private void sendText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}

package com.starurdu.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class KeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private boolean englishMode = false;
    private boolean symbolsMode = false;
    private boolean shiftMode = false;

    private final String[][] urduRows = {
        {"خ","ح","ج","چ","ث","ت","ٹ","ب","پ","ا"},
        {"ص","ش","س","ژ","ز","ڑ","ر","ذ","ڈ","د"},
        {"ل","گ","ک","ق","ف","غ","ع","ظ","ط","ض"},
        {"ک","ے","ئ","ی","ء","ھ","ہ","و","ن"}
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
        keyboard.setPadding(dp(3), dp(3), dp(3), dp(4));
        keyboard.setBackgroundColor(Color.rgb(29, 32, 35));
        createKeyboard();
        return keyboard;
    }

    private void createKeyboard() {
        if (keyboard == null) return;
        keyboard.removeAllViews();
        addToolbar();
        addUtilityBar();

        if (symbolsMode) {
            for (String[] row : symbolRows) addCharacterRow(row, 0.0f, 0.0f, true);
        } else if (englishMode) {
            addEnglishRows();
        } else {
            addCharacterRow(urduRows[0], 0.0f, 0.0f, false);
            addCharacterRow(urduRows[1], 0.0f, 0.0f, false);
            addCharacterRow(urduRows[2], 0.0f, 0.0f, false);
            addUrduLastRow();
        }
        addBottomRow();
    }

    private void addToolbar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(4), 0, dp(4), dp(2));
        bar.setBackgroundColor(Color.rgb(29, 32, 35));

        String[] labels = {"☷", "▧", "غزل", "▤✓", "▤＋", "•••"};
        for (int i = 0; i < labels.length; i++) {
            final int item = i;
            TextView tool = new TextView(this);
            tool.setText(labels[i]);
            tool.setTextColor(i == 5 ? Color.WHITE : Color.rgb(220, 225, 230));
            tool.setTextSize(i == 2 ? 16 : 21);
            tool.setTypeface(Typeface.DEFAULT_BOLD);
            tool.setGravity(Gravity.CENTER);
            if (i == 5) {
                GradientDrawable blue = new GradientDrawable();
                blue.setColor(Color.rgb(0, 105, 220));
                blue.setShape(GradientDrawable.OVAL);
                tool.setBackground(blue);
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(43), 1f);
            lp.setMargins(dp(2), 0, dp(2), 0);
            bar.addView(tool, lp);
            tool.setOnClickListener(v -> {
                if (item == 2) sendText("غزل");
                else if (item == 5) toggleSymbols();
                else if (item == 1) pasteClipboard();
                else if (item == 3) sendText("✓");
                else if (item == 4) sendText("＋");
                else sendText("🙂");
            });
        }
        keyboard.addView(bar, new LinearLayout.LayoutParams(-1, dp(47)));
    }

    private void addUtilityBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(5), 0, dp(5), 0);

        TextView down = utility("⌄", 25);
        down.setBackground(round(Color.WHITE, 100));
        down.setTextColor(Color.rgb(70, 75, 80));
        bar.addView(down, new LinearLayout.LayoutParams(dp(34), dp(34)));
        down.setOnClickListener(v -> requestHideSelf(0));

        addDivider(bar);
        View space = new View(this);
        bar.addView(space, new LinearLayout.LayoutParams(0, 1, 1f));
        addDivider(bar);

        TextView keyboardIcon = utility("▦", 22);
        bar.addView(keyboardIcon, new LinearLayout.LayoutParams(dp(42), dp(36)));
        keyboardIcon.setOnClickListener(v -> {
            englishMode = !englishMode;
            symbolsMode = false;
            createKeyboard();
        });

        TextView mic = utility("🎙", 22);
        bar.addView(mic, new LinearLayout.LayoutParams(dp(42), dp(36)));
        mic.setOnClickListener(v -> Toast.makeText(this, "Voice input is not available yet", Toast.LENGTH_SHORT).show());

        keyboard.addView(bar, new LinearLayout.LayoutParams(-1, dp(41)));
    }

    private TextView utility(String label, int size) {
        TextView view = new TextView(this);
        view.setText(label);
        view.setTextSize(size);
        view.setTextColor(Color.rgb(205, 211, 216));
        view.setGravity(Gravity.CENTER);
        return view;
    }

    private void addDivider(LinearLayout bar) {
        View divider = new View(this);
        divider.setBackgroundColor(Color.rgb(65, 70, 75));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(1), dp(31));
        lp.setMargins(dp(7), 0, dp(7), 0);
        bar.addView(divider, lp);
    }

    private void addUrduLastRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        for (String letter : urduRows[3]) {
            Button key = makeKey(letter, "", false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), 1f);
            lp.setMargins(dp(2), dp(2), dp(2), dp(2));
            row.addView(key, lp);
        }
        Button delete = makeKey("⌫", "", true);
        delete.setTextSize(25);
        delete.setOnClickListener(v -> deleteOne());
        LinearLayout.LayoutParams deleteLp = new LinearLayout.LayoutParams(0, dp(46), 1f);
        deleteLp.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(delete, deleteLp);
        keyboard.addView(row, new LinearLayout.LayoutParams(-1, dp(54)));
    }

    private void addEnglishRows() {
        String[] first = englishRows[0];
        addCharacterRow(first, 0f, 0f, false);
        addCharacterRow(englishRows[1], 0.45f, 0.45f, false);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        addActionKey(row, "⇧", 1.25f, () -> {
            shiftMode = !shiftMode;
            createKeyboard();
        }, true);
        for (String letter : englishRows[2]) {
            addLetter(row, letter, 1f);
        }
        addActionKey(row, "⌫", 1.25f, this::deleteOne, true);
        keyboard.addView(row);
    }

    private void addCharacterRow(String[] values, float leftInset, float rightInset, boolean small) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        if (leftInset > 0) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, leftInset));
        for (String raw : values) {
            String value = raw.trim();
            String hint = (!symbolsMode && englishMode && values == englishRows[0])
                    ? String.valueOf((values.length == 10 ? (row.getChildCount()) % 10 : 0)) : "";
            addLetter(row, value, 1f, hint, small);
        }
        if (rightInset > 0) row.addView(new View(this), new LinearLayout.LayoutParams(0, 1, rightInset));
        keyboard.addView(row, new LinearLayout.LayoutParams(-1, dp(54)));
    }

    private void addLetter(LinearLayout row, String value, float weight) {
        addLetter(row, value, weight, "", false);
    }

    private void addLetter(LinearLayout row, String value, float weight, String hint, boolean small) {
        Button key = makeKey(value, hint, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(46), weight);
        lp.setMargins(dp(2), dp(2), dp(2), dp(2));
        row.addView(key, lp);
    }

    private void addBottomRow() {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);

        addActionKey(row, symbolsMode ? "ABC" : "?123", 1.1f, this::toggleSymbols, true);
        addActionKey(row, englishMode ? "اردو" : "ABC", 0.95f, () -> {
            englishMode = !englishMode;
            symbolsMode = false;
            shiftMode = false;
            createKeyboard();
        }, true);
        addActionKey(row, englishMode ? "English" : "Easy Urdu", 3.8f,
                () -> sendText(" "), false);
        addActionKey(row, englishMode ? "." : "،", 0.75f,
                () -> sendText(englishMode ? "." : "،"), true);
        addActionKey(row, "☻", 0.85f, () -> sendText("🙂"), true);
        addActionKey(row, "⌕", 1.15f, () -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.performEditorAction(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);
        }, true);

        keyboard.addView(row, new LinearLayout.LayoutParams(-1, dp(54)));
    }

    private void addActionKey(LinearLayout row, String label, float weight,
                              Runnable action, boolean special) {
        Button button = makeKey(label, "", special);
        button.setTextSize(label.length() > 3 ? 13 : 20);
        button.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(49), weight);
        lp.setMargins(dp(2), dp(3), dp(2), dp(2));
        row.addView(button, lp);
    }

    private Button makeKey(String label, String hint, boolean special) {
        Button button = new Button(this);
        button.setText(hint.isEmpty() ? label : label + "\n" + hint);
        button.setTextColor(Color.WHITE);
        button.setTextSize(hint.isEmpty() ? (label.length() > 2 ? 14 : 22) : 17);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT);
        button.setPadding(0, 0, 0, 0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setMinWidth(0);\n        button.setIncludeFontPadding(false);
        button.setBackground(keyBackground(special));
        button.setOnClickListener(v -> {
            String value = label;
            if (shiftMode && englishMode && value.length() == 1) {
                value = value.toUpperCase();
                shiftMode = false;
                createKeyboard();
            }
            sendText(value);
        });
        return button;
    }

    private GradientDrawable keyBackground(boolean special) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(special ? Color.rgb(48, 54, 60) : Color.rgb(57, 63, 69));
        shape.setCornerRadius(dp(7));
        shape.setStroke(dp(1), Color.rgb(68, 74, 80));
        return shape;
    }

    private GradientDrawable round(int color, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(radius));
        return shape;
    }

    private void toggleSymbols() {
        symbolsMode = !symbolsMode;
        createKeyboard();
    }

    private void pasteClipboard() {
        ClipboardManager manager = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (manager != null && manager.hasPrimaryClip()) {
            ClipData clip = manager.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence value = clip.getItemAt(0).coerceToText(this);
                if (value != null) sendText(value.toString());
            }
        } else {
            Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteOne() {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.deleteSurroundingText(1, 0);
    }

    private void sendText(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}

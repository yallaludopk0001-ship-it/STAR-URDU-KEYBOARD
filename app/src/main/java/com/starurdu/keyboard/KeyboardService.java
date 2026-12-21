
package com.starurdu.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.Gravity;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.ViewGroup;
import android.widget.TextView;

public class KeyboardService extends InputMethodService {

    private LinearLayout keyboard;
    private boolean englishMode = false;

    private final String[][] urduRows = {
        {"ق","و","ع","ر","ت","ے","ء","ی","ہ"},
        {"ا","س","د","ف","گ","ح","ج","ک","ل"},
        {"ز","ش","چ","ب","ن","م","پ"}
    };

    private final String[][] englishRows = {
        {"q","w","e","r","t","y","u","i","o","p"},
        {"a","s","d","f","g","h","j","k","l"},
        {"z","x","c","v","b","n","m"}
    };

    @Override
    public View onCreateInputView() {

        keyboard = new LinearLayout(this);
        keyboard.setOrientation(LinearLayout.VERTICAL);
        keyboard.setPadding(4, 8, 4, 8);
        keyboard.setBackgroundColor(Color.rgb(15, 23, 42));

        createKeyboard();

        return keyboard;
    }

    private void createKeyboard() {

        keyboard.removeAllViews();

        String[][] rows = englishMode ? englishRows : urduRows;

        for (String[] row : rows) {

            LinearLayout rowLayout = new LinearLayout(this);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            rowLayout.setGravity(Gravity.CENTER);

            for (String key : row) {

                Button button = createButton(key);

                LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(
                        0,
                        52,
                        1
                    );

                params.setMargins(2, 3, 2, 3);

                rowLayout.addView(button, params);
            }

            keyboard.addView(rowLayout);
        }

        addSpecialRow();
    }

    private Button createButton(String text) {

        Button button = new Button(this);

        button.setText(text);
        button.setTextSize(20);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT_BOLD);
        button.setPadding(0, 0, 0, 0);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(51, 65, 85));
        shape.setCornerRadius(12);

        button.setBackground(shape);

        button.setOnClickListener(v -> {

            InputConnection connection =
                getCurrentInputConnection();

            if (connection != null) {
                connection.commitText(text, 1);
            }
        });

        return button;
    }

    private void addSpecialRow() {

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        addSpecialButton(row, "⇧", 1, () -> {
            englishMode = !englishMode;
            createKeyboard();
        });

        addSpecialButton(row, "123", 1, () -> {
            englishMode = !englishMode;
            createKeyboard();
        });

        addSpecialButton(row, "Space", 3, () -> {
            sendText(" ");
        });

        addSpecialButton(row, "⌫", 1, () -> {
            InputConnection connection =
                getCurrentInputConnection();

            if (connection != null) {
                connection.deleteSurroundingText(1, 0);
            }
        });

        addSpecialButton(row, "↵", 1, () -> {
            InputConnection connection =
                getCurrentInputConnection();

            if (connection != null) {
                connection.commitText("\n", 1);
            }
        });

        keyboard.addView(row);
    }

    private void addSpecialButton(
        LinearLayout row,
        String text,
        int weight,
        Runnable action
    ) {

        Button button = createButton(text);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                0,
                48,
                weight
            );

        params.setMargins(2, 3, 2, 3);

        button.setOnClickListener(v -> action.run());

        row.addView(button, params);
    }

    private void sendText(String text) {

        InputConnection connection =
            getCurrentInputConnection();

        if (connection != null) {
            connection.commitText(text, 1);
        }
    }
}

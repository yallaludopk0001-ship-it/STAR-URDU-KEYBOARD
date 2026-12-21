
package com.starurdu.keyboard;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 50, 35, 35);
        layout.setGravity(Gravity.CENTER);
        layout.setBackgroundColor(Color.rgb(15, 23, 42));

        TextView title = new TextView(this);
        title.setText("STAR URDU KEYBOARD");
        title.setTextSize(26);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Smart Urdu & English Keyboard");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);

        Button enableButton = new Button(this);
        enableButton.setText("Enable Keyboard");

        enableButton.setOnClickListener(v -> {
            startActivity(new Intent(
                "android.settings.INPUT_METHOD_SETTINGS"
            ));
        });

        Button selectButton = new Button(this);
        selectButton.setText("Select STAR Keyboard");

        selectButton.setOnClickListener(v -> {
            InputMethodManager imm =
                (InputMethodManager) getSystemService(
                    Context.INPUT_METHOD_SERVICE
                );

            if (imm != null) {
                imm.showInputMethodPicker();
            }
        });

        layout.addView(title);
        layout.addView(subtitle);

        layout.addView(enableButton);
        layout.addView(selectButton);

        setContentView(layout);
    }
}

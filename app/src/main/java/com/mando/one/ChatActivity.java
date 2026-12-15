
package com.mando.one;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;

public class ChatActivity extends Activity {

    private LinearLayout messages;
    private EditText input;
    private ScrollView scroll;

    private final int WHITE = Color.rgb(244, 247, 255);
    private final int BLUE = Color.rgb(64, 119, 255);
    private final int MUTED = Color.rgb(151, 165, 190);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        messages = findViewById(R.id.chatMessages);
        input = findViewById(R.id.chatMessageInput);
        scroll = findViewById(R.id.chatMessagesScroll);

        TextView name = findViewById(R.id.chatName);

        String username = getIntent().getStringExtra("username");

        if (username != null && !username.trim().isEmpty()) {
            name.setText(username);
        }

        findViewById(R.id.chatBack).setOnClickListener(v -> finish());

        findViewById(R.id.chatSend).setOnClickListener(v -> sendMessage());

        addMessage("مرحبًا بك في محادثة MANDO ONE", false);
    }

    private void sendMessage() {
        String message = input.getText().toString().trim();

        if (message.isEmpty()) {
            return;
        }

        addMessage(message, true);
        input.setText("");
    }

    private void addMessage(String value, boolean mine) {

        TextView bubble = new TextView(this);

        bubble.setText(value);
        bubble.setTextColor(WHITE);
        bubble.setTextSize(14);
        bubble.setPadding(dp(14), dp(11), dp(14), dp(11));
        bubble.setTypeface(Typeface.DEFAULT);

        GradientDrawable background = new GradientDrawable();
        background.setColor(mine ? BLUE : Color.rgb(24, 38, 65));
        background.setCornerRadius(dp(17));

        bubble.setBackground(background);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        -2, -2);

        params.gravity = mine ? Gravity.RIGHT : Gravity.LEFT;
        params.setMargins(0, dp(5), 0, dp(5));

        messages.addView(bubble, params);

        scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
    }

    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
}

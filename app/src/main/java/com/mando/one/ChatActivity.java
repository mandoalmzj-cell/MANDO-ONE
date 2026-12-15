
package com.mando.one;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ChatActivity extends Activity {

    private final int BG = Color.rgb(9, 16, 34);
    private final int CARD = Color.rgb(18, 29, 53);
    private final int BLUE = Color.rgb(64, 119, 255);
    private final int WHITE = Color.rgb(244, 247, 255);
    private final int MUTED = Color.rgb(151, 165, 190);
    private final int RECEIVED = Color.rgb(28, 41, 65);

    private LinearLayout messagesLayout;
    private ScrollView messagesScroll;
    private EditText messageInput;

    private SharedPreferences prefs;
    private JSONArray messages;

    private String username;
    private String storageKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        setContentView(R.layout.activity_chat);

        prefs = getSharedPreferences(
                "mando_one_chats", MODE_PRIVATE);

        username = getIntent().getStringExtra("username");

        if (username == null || username.trim().isEmpty()) {
            username = "محادثة جديدة";
        }

        storageKey = "chat_" + username;

        messagesLayout = findViewById(R.id.chatMessages);
        messagesScroll = findViewById(R.id.chatMessagesScroll);
        messageInput = findViewById(R.id.chatMessageInput);

        TextView chatName = findViewById(R.id.chatName);
        View backButton = findViewById(R.id.chatBack);
        View sendButton = findViewById(R.id.chatSend);

        chatName.setText(username);

        backButton.setOnClickListener(v -> finish());

        sendButton.setOnClickListener(v -> sendMessage());

        messageInput.setOnEditorActionListener(
                (view, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_SEND
                            || actionId == EditorInfo.IME_ACTION_GO
                            || actionId == EditorInfo.IME_ACTION_DONE) {

                        sendMessage();
                        return true;
                    }

                    return false;
                });

        loadMessages();
        displayMessages();
    }

    private void loadMessages() {

        try {
            String saved = prefs.getString(storageKey, "[]");
            messages = new JSONArray(saved);

        } catch (Exception e) {
            messages = new JSONArray();
        }
    }

    private void saveMessages() {

        prefs.edit()
                .putString(storageKey, messages.toString())
                .apply();
    }

    private void sendMessage() {

        String content = messageInput.getText()
                .toString().trim();

        if (content.isEmpty()) {
            return;
        }

        try {

            JSONObject message = new JSONObject();

            message.put("text", content);
            message.put("mine", true);
            message.put("time", getCurrentTime());

            messages.put(message);

            saveMessages();

            messageInput.setText("");

            displayMessages();

            messageInput.requestFocus();

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "تعذر حفظ الرسالة",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void displayMessages() {

        messagesLayout.removeAllViews();

        if (messages.length() == 0) {

            TextView empty = text(
                    "ابدأ محادثتك بكتابة رسالة",
                    14,
                    MUTED,
                    false
            );

            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(15), dp(25), dp(15), dp(25));

            messagesLayout.addView(empty,
                    new LinearLayout.LayoutParams(
                            -1, -2));

        } else {

            for (int i = 0; i < messages.length(); i++) {

                JSONObject message = messages.optJSONObject(i);

                if (message == null) {
                    continue;
                }

                String content = message.optString("text", "");
                boolean mine = message.optBoolean("mine", false);
                String time = message.optString("time", "");

                addMessage(content, time, mine, i);
            }
        }

        scrollToBottom();
    }

    private void addMessage(
            String content,
            String time,
            boolean mine,
            int messageIndex) {

        LinearLayout row = new LinearLayout(this);

        row.setGravity(
                mine ? Gravity.END : Gravity.START);

        row.setPadding(
                dp(3), dp(5), dp(3), dp(5));

        LinearLayout bubble = new LinearLayout(this);

        bubble.setOrientation(LinearLayout.VERTICAL);
        bubble.setPadding(
                dp(13), dp(9), dp(13), dp(7));

        bubble.setBackground(round(
                mine ? BLUE : RECEIVED,
                17
        ));

        TextView body = text(
                content,
                15,
                WHITE,
                false
        );

        body.setGravity(Gravity.RIGHT);
        body.setTextIsSelectable(true);

        bubble.addView(body);

        TextView timestamp = text(
                time,
                10,
                Color.rgb(210, 220, 240),
                false
        );

        timestamp.setGravity(Gravity.LEFT);

        LinearLayout.LayoutParams timeParams =
                new LinearLayout.LayoutParams(
                        -1, -2);

        timeParams.topMargin = dp(5);

        bubble.addView(timestamp, timeParams);

        LinearLayout.LayoutParams bubbleParams =
                new LinearLayout.LayoutParams(
                        dp(270), -2);

        bubbleParams.gravity =
                mine ? Gravity.END : Gravity.START;

        row.addView(bubble, bubbleParams);

        bubble.setOnLongClickListener(v -> {

            showMessageOptions(messageIndex, content);

            return true;
        });

        messagesLayout.addView(row);
    }

    private void showMessageOptions(
            int index,
            String content) {

        String[] options = {
                "نسخ الرسالة",
                "حذف الرسالة"
        };

        new AlertDialog.Builder(this)
                .setTitle("خيارات الرسالة")
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {

                        ClipboardManager clipboard =
                                (ClipboardManager) getSystemService(
                                        Context.CLIPBOARD_SERVICE);

                        clipboard.setPrimaryClip(
                                ClipData.newPlainText(
                                        "message", content));

                        Toast.makeText(
                                this,
                                "تم نسخ الرسالة",
                                Toast.LENGTH_SHORT
                        ).show();

                    } else {

                        confirmDeleteMessage(index);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void confirmDeleteMessage(int index) {

        new AlertDialog.Builder(this)
                .setTitle("حذف الرسالة")
                .setMessage("هل تريد حذف هذه الرسالة من هذا الهاتف؟")
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("حذف", (dialog, which) -> {

                    if (index >= 0 && index < messages.length()) {

                        messages.remove(index);

                        saveMessages();
                        displayMessages();
                    }
                })
                .show();
    }

    private String getCurrentTime() {

        SimpleDateFormat format =
                new SimpleDateFormat(
                        "hh:mm a",
                        Locale.getDefault());

        return format.format(new Date());
    }

    private void scrollToBottom() {

        messagesScroll.post(() ->
                messagesScroll.fullScroll(View.FOCUS_DOWN));
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold) {

        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);

        t.setTypeface(
                Typeface.DEFAULT,
                bold ? Typeface.BOLD : Typeface.NORMAL);

        return t;
    }

    private GradientDrawable round(
            int color,
            int radius) {

        GradientDrawable d = new GradientDrawable();

        d.setColor(color);
        d.setCornerRadius(dp(radius));

        return d;
    }

    private int dp(float value) {

        return (int) (
                value *
                getResources().getDisplayMetrics().density
                + 0.5f
        );
    }
}

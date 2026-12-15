
package com.mando.one;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.EditText;

import org.json.JSONArray;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(9, 16, 34);
    private final int CARD = Color.rgb(18, 29, 53);
    private final int BLUE = Color.rgb(64, 119, 255);
    private final int WHITE = Color.rgb(244, 247, 255);
    private final int MUTED = Color.rgb(151, 165, 190);

    private LinearLayout root;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        buildHome();
    }

    private void buildHome() {

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(12), dp(18), dp(8));

        setContentView(root);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView logo = text("M", 25, BLUE, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(round(BLUE, 18));

        header.addView(logo,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(12), 0, 0, 0);

        titleBox.addView(text("MANDO ONE", 19, WHITE, true));
        titleBox.addView(text("ابقَ على اتصال", 12, MUTED, false));

        header.addView(titleBox,
                new LinearLayout.LayoutParams(0, -2, 1));

        TextView addButton = text("＋", 29, WHITE, false);

        addButton.setOnClickListener(v -> {

            EditText nameInput = new EditText(this);
            nameInput.setSingleLine(true);
            nameInput.setHint("اكتب اسم الشخص");
            nameInput.setTextColor(WHITE);
            nameInput.setHintTextColor(MUTED);
            nameInput.setPadding(dp(16), dp(12), dp(16), dp(12));

            new AlertDialog.Builder(this)
                    .setTitle("محادثة جديدة")
                    .setMessage("اكتب اسم الشخص لفتح المحادثة")
                    .setView(nameInput)
                    .setNegativeButton("إلغاء", null)
                    .setPositiveButton("فتح", (dialog, which) -> {

                        String username = nameInput.getText()
                                .toString().trim();

                        if (!username.isEmpty()) {
                            saveConversation(username);
                            buildHome();
                            openChat(username);
                        }

                    })
                    .show();
        });

        header.addView(addButton);
        root.addView(header);

        TextView heading = text("الدردشات", 27, WHITE, true);
        heading.setGravity(Gravity.RIGHT);

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(28);

        root.addView(heading, hp);

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(14);
        search.setTextColor(WHITE);
        search.setHintTextColor(MUTED);
        search.setHint("ابحث عن محادثة...");
        search.setPadding(dp(16), 0, dp(16), 0);
        search.setBackground(round(CARD, 16));

        LinearLayout.LayoutParams sp =
                new LinearLayout.LayoutParams(-1, dp(48));
        sp.topMargin = dp(17);

        root.addView(search, sp);

        LinearLayout filters = new LinearLayout(this);
        filters.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        filters.setPadding(0, dp(18), 0, dp(15));

        filters.addView(chip("الكل", true));
        filters.addView(chip("غير مقروءة", false));
        filters.addView(chip("المفضلة", false));

        root.addView(filters);

        ScrollView scroll = new ScrollView(this);

        LinearLayout chats = new LinearLayout(this);
        chats.setOrientation(LinearLayout.VERTICAL);

        addChat(chats, "أ", "أحمد محمد",
                "إزيك؟ عامل إيه النهارده؟", "8:42 م", "2",
                Color.rgb(46, 102, 177));

        addChat(chats, "م", "محمد",
                "وصلت الصور، تسلم ❤️", "7:35 م", "",
                Color.rgb(105, 76, 165));

        addChat(chats, "س", "سارة",
                "تمام، نتكلم بعدين", "6:20 م", "1",
                Color.rgb(177, 93, 125));

        addChat(chats, "ع", "مجموعة الأصدقاء",
                "علي: هنخرج بكرة؟", "5:10 م", "5",
                Color.rgb(46, 137, 116));

        addChat(chats, "M", "MANDO ONE",
                "مرحبًا بك في عالم التواصل", "أمس", "",
                BLUE);

        JSONArray savedNames = loadSavedConversations();

        for (int i = 0; i < savedNames.length(); i++) {

            String name = savedNames.optString(i, "").trim();

            if (!name.isEmpty() && !isDefaultChat(name)) {

                String letter = name.substring(0, 1);

                addChat(chats, letter, name,
                        "ابدأ محادثتك الآن", "", "", BLUE);
            }
        }

        scroll.addView(chats);

        search.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                String query = s.toString().trim().toLowerCase();

                for (int i = 0; i < chats.getChildCount(); i++) {

                    LinearLayout item =
                            (LinearLayout) chats.getChildAt(i);

                    LinearLayout details =
                            (LinearLayout) item.getChildAt(1);

                    TextView nameView =
                            (TextView) details.getChildAt(0);

                    String name = nameView.getText()
                            .toString().toLowerCase();

                    item.setVisibility(
                            name.contains(query) ? View.VISIBLE : View.GONE
                    );
                }
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        root.addView(scroll,
                new LinearLayout.LayoutParams(0, 0, 1));

        View divider = new View(this);
        divider.setBackgroundColor(CARD);

        root.addView(divider,
                new LinearLayout.LayoutParams(-1, dp(1)));

        LinearLayout nav = new LinearLayout(this);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(10), 0, dp(4));

        addNav(nav, "▤", "الدردشات", true);
        addNav(nav, "☎", "المكالمات", false);
        addNav(nav, "♙", "الأصدقاء", false);
        addNav(nav, "◎", "قريبون", false);
        addNav(nav, "◉", "حسابي", false);

        root.addView(nav);
    }

    private void saveConversation(String username) {

        SharedPreferences prefs =
                getSharedPreferences("mando_one_chats", MODE_PRIVATE);

        JSONArray names;

        try {
            names = new JSONArray(
                    prefs.getString("conversation_names", "[]")
            );
        } catch (Exception e) {
            names = new JSONArray();
        }

        for (int i = 0; i < names.length(); i++) {
            if (username.equalsIgnoreCase(names.optString(i))) {
                return;
            }
        }

        names.put(username);

        prefs.edit()
                .putString("conversation_names", names.toString())
                .apply();
    }

    private JSONArray loadSavedConversations() {

        SharedPreferences prefs =
                getSharedPreferences("mando_one_chats", MODE_PRIVATE);

        try {
            return new JSONArray(
                    prefs.getString("conversation_names", "[]")
            );
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private boolean isDefaultChat(String name) {

        return name.equals("أحمد محمد")
                || name.equals("محمد")
                || name.equals("سارة")
                || name.equals("مجموعة الأصدقاء")
                || name.equals("MANDO ONE");
    }

    private void addChat(LinearLayout parent,
            String letter, String name, String message,
            String time, String unread, int avatarColor) {

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(13), 0, dp(13));
        row.setClickable(true);
        row.setFocusable(true);

        row.setOnClickListener(v -> openChat(name));

        TextView avatar = text(letter, 22, WHITE, true);
        avatar.setGravity(Gravity.CENTER);
        avatar.setBackground(round(avatarColor, 50));

        row.addView(avatar,
                new LinearLayout.LayoutParams(dp(49), dp(49)));

        LinearLayout details = new LinearLayout(this);
        details.setOrientation(LinearLayout.VERTICAL);
        details.setPadding(dp(12), 0, dp(5), 0);

        details.addView(text(name, 15, WHITE, true));

        TextView msg = text(message, 12, MUTED, false);
        msg.setSingleLine(true);
        details.addView(msg);

        row.addView(details,
                new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout info = new LinearLayout(this);
        info.setGravity(Gravity.CENTER);
        info.setOrientation(LinearLayout.VERTICAL);

        info.addView(text(time, 10, MUTED, false));

        if (!unread.isEmpty()) {

            TextView count = text(unread, 10, WHITE, true);
            count.setGravity(Gravity.CENTER);
            count.setBackground(round(BLUE, 30));

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(dp(21), dp(21));
            cp.topMargin = dp(5);

            info.addView(count, cp);
        }

        row.addView(info);
        parent.addView(row);
    }

    private void openChat(String username) {

        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
    }

    private TextView chip(String value, boolean selected) {

        TextView v = text(value, 12,
                selected ? WHITE : MUTED, selected);

        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(15), dp(9), dp(15), dp(9));
        v.setBackground(round(selected ? BLUE : CARD, 30));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = dp(7);

        v.setLayoutParams(p);

        return v;
    }

    private void addNav(LinearLayout parent,
            String icon, String label, boolean selected) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);

        TextView symbol = text(icon, 22,
                selected ? BLUE : MUTED, true);
        symbol.setGravity(Gravity.CENTER);

        TextView caption = text(label, 10,
                selected ? BLUE : MUTED, selected);
        caption.setGravity(Gravity.CENTER);

        item.addView(symbol);
        item.addView(caption);

        parent.addView(item,
                new LinearLayout.LayoutParams(0, -2, 1));
    }

    private TextView text(String value, int size,
            int color, boolean bold) {

        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);

        t.setTypeface(Typeface.DEFAULT,
                bold ? Typeface.BOLD : Typeface.NORMAL);

        return t;
    }

    private GradientDrawable round(int color, int radius) {

        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));

        return d;
    }

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
}

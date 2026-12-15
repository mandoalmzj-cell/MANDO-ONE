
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

import android.text.TextWatcher;
import android.text.Editable;

import org.json.JSONArray;

import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(9, 16, 34);
    private final int CARD = Color.rgb(18, 29, 53);
    private final int BLUE = Color.rgb(64, 119, 255);
    private final int WHITE = Color.rgb(244, 247, 255);
    private final int MUTED = Color.rgb(151, 165, 190);
    private final int RED = Color.rgb(240, 91, 104);

    private LinearLayout root;
    private LinearLayout chats;

    private EditText search;

    private TextView allFilter;
    private TextView unreadFilter;
    private TextView favoriteFilter;

    private String activeFilter = "all";
    private String currentQuery = "";

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences(
                "mando_one_chats", MODE_PRIVATE);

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
        addButton.setGravity(Gravity.CENTER);
        addButton.setOnClickListener(v -> showNewChatDialog());

        header.addView(addButton,
                new LinearLayout.LayoutParams(dp(48), dp(48)));

        root.addView(header);

        TextView heading = text("الدردشات", 27, WHITE, true);
        heading.setGravity(Gravity.RIGHT);

        LinearLayout.LayoutParams hp =
                new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(28);

        root.addView(heading, hp);

        search = new EditText(this);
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

        allFilter = createFilter("الكل", "all");
        unreadFilter = createFilter("غير مقروءة", "unread");
        favoriteFilter = createFilter("المفضلة", "favorites");

        filters.addView(allFilter);
        filters.addView(unreadFilter);
        filters.addView(favoriteFilter);

        root.addView(filters);

        ScrollView scroll = new ScrollView(this);

        chats = new LinearLayout(this);
        chats.setOrientation(LinearLayout.VERTICAL);

        loadDefaultChats();
        loadSavedChats();

        scroll.addView(chats);

        search.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count) {

                currentQuery = s.toString().trim().toLowerCase();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {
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

        updateFilterButtons();
        applyFilters();
    }

    private void loadDefaultChats() {

        addChat("أ", "أحمد محمد",
                "إزيك؟ عامل إيه النهارده؟", "8:42 م", "2",
                Color.rgb(46, 102, 177), true);

        addChat("م", "محمد",
                "وصلت الصور، تسلم ❤️", "7:35 م", "",
                Color.rgb(105, 76, 165), false);

        addChat("س", "سارة",
                "تمام، نتكلم بعدين", "6:20 م", "1",
                Color.rgb(177, 93, 125), true);

        addChat("ع", "مجموعة الأصدقاء",
                "علي: هنخرج بكرة؟", "5:10 م", "5",
                Color.rgb(46, 137, 116), true);

        addChat("M", "MANDO ONE",
                "مرحبًا بك في عالم التواصل", "أمس", "",
                BLUE, false);
    }

    private void loadSavedChats() {

        JSONArray names = loadSavedNames();

        for (int i = 0; i < names.length(); i++) {

            String name = names.optString(i, "").trim();

            if (!name.isEmpty() && !isDefaultChat(name)) {

                String letter = name.substring(0, 1);

                addChat(letter, name,
                        "ابدأ محادثتك الآن", "", "",
                        BLUE, false);
            }
        }
    }

    private void showNewChatDialog() {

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

                    if (username.isEmpty()) {
                        return;
                    }

                    saveConversation(username);
                    buildHome();
                    openChat(username);
                })
                .show();
    }

    private void saveConversation(String username) {

        JSONArray names = loadSavedNames();

        boolean exists = false;

        for (int i = 0; i < names.length(); i++) {

            if (username.equalsIgnoreCase(names.optString(i))) {
                exists = true;
                break;
            }
        }

        if (!exists && !isDefaultChat(username)) {
            names.put(username);
        }

        prefs.edit()
                .putString("conversation_names", names.toString())
                .apply();

        Set<String> hidden = getSavedSet("hidden_chats");
        hidden.remove(username);
        saveSet("hidden_chats", hidden);
    }

    private JSONArray loadSavedNames() {

        try {
            return new JSONArray(
                    prefs.getString("conversation_names", "[]")
            );
        } catch (Exception e) {
            return new JSONArray();
        }
    }

    private void addChat(
            String letter,
            String name,
            String message,
            String time,
            String unread,
            int avatarColor,
            boolean hasUnread) {

        if (getSavedSet("hidden_chats").contains(name)) {
            return;
        }

        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(13), 0, dp(13));
        row.setClickable(true);
        row.setFocusable(true);

        row.setTag(new Object[]{name, hasUnread});

        row.setOnClickListener(v -> openChat(name));

        row.setOnLongClickListener(v -> {
            showChatOptions(name);
            return true;
        });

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
        chats.addView(row);
    }

    private void showChatOptions(String name) {

        boolean favorite =
                getSavedSet("favorite_chats").contains(name);

        String favoriteText = favorite
                ? "إزالة من المفضلة"
                : "إضافة إلى المفضلة";

        String[] options = {
                favoriteText,
                "حذف من قائمة الدردشات"
        };

        new AlertDialog.Builder(this)
                .setTitle(name)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        toggleFavorite(name);
                    } else {
                        confirmDelete(name);
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void toggleFavorite(String name) {

        Set<String> favorites = getSavedSet("favorite_chats");

        if (favorites.contains(name)) {
            favorites.remove(name);
        } else {
            favorites.add(name);
        }

        saveSet("favorite_chats", favorites);

        buildHome();
    }

    private void confirmDelete(String name) {

        new AlertDialog.Builder(this)
                .setTitle("حذف المحادثة من القائمة؟")
                .setMessage(
                        "سيتم إخفاء المحادثة من قائمة الدردشات. " +
                        "لن يتم حذف الرسائل المحفوظة داخل المحادثة."
                )
                .setNegativeButton("إلغاء", null)
                .setPositiveButton("حذف", (dialog, which) -> {

                    Set<String> hidden = getSavedSet("hidden_chats");
                    hidden.add(name);
                    saveSet("hidden_chats", hidden);

                    Set<String> favorites =
                            getSavedSet("favorite_chats");
                    favorites.remove(name);
                    saveSet("favorite_chats", favorites);

                    buildHome();
                })
                .show();
    }

    private TextView createFilter(String label, String filter) {

        TextView button = text(label, 12, MUTED, false);

        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(13), dp(9), dp(13), dp(9));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = dp(6);

        button.setLayoutParams(p);

        button.setOnClickListener(v -> {
            activeFilter = filter;
            updateFilterButtons();
            applyFilters();
        });

        return button;
    }

    private void updateFilterButtons() {

        setFilterStyle(allFilter, activeFilter.equals("all"));
        setFilterStyle(unreadFilter, activeFilter.equals("unread"));
        setFilterStyle(favoriteFilter, activeFilter.equals("favorites"));
    }

    private void setFilterStyle(TextView button, boolean selected) {

        button.setTextColor(selected ? WHITE : MUTED);
        button.setTypeface(Typeface.DEFAULT,
                selected ? Typeface.BOLD : Typeface.NORMAL);

        button.setBackground(round(
                selected ? BLUE : CARD, 30));
    }

    private void applyFilters() {

        Set<String> favorites = getSavedSet("favorite_chats");

        for (int i = 0; i < chats.getChildCount(); i++) {

            LinearLayout row =
                    (LinearLayout) chats.getChildAt(i);

            Object[] data = (Object[]) row.getTag();

            String name = ((String) data[0]).toLowerCase();
            boolean unread = (Boolean) data[1];

            boolean matchesSearch =
                    name.contains(currentQuery);

            boolean matchesFilter = true;

            if (activeFilter.equals("unread")) {
                matchesFilter = unread;
            } else if (activeFilter.equals("favorites")) {
                matchesFilter = favorites.contains((String) data[0]);
            }

            row.setVisibility(
                    matchesSearch && matchesFilter
                            ? View.VISIBLE : View.GONE
            );
        }
    }

    private Set<String> getSavedSet(String key) {

        Set<String> saved = prefs.getStringSet(key, null);

        if (saved == null) {
            return new HashSet<>();
        }

        return new HashSet<>(saved);
    }

    private void saveSet(String key, Set<String> values) {

        prefs.edit()
                .putStringSet(key, new HashSet<>(values))
                .apply();
    }

    private boolean isDefaultChat(String name) {

        return name.equalsIgnoreCase("أحمد محمد")
                || name.equalsIgnoreCase("محمد")
                || name.equalsIgnoreCase("سارة")
                || name.equalsIgnoreCase("مجموعة الأصدقاء")
                || name.equalsIgnoreCase("MANDO ONE");
    }

    private void openChat(String username) {

        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra("username", username);
        startActivity(intent);
    }

    private void addNav(
            LinearLayout parent,
            String icon,
            String label,
            boolean selected) {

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

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold) {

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

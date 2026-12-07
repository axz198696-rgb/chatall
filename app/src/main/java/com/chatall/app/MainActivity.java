
package com.chatall.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends Activity {

    LinearLayout main, content, bottom;
    ArrayList<String> rooms = new ArrayList<>();
    ArrayList<String> friends = new ArrayList<>();
    HashMap<String, ArrayList<String>> messages = new HashMap<>();

    String username = "مستخدم CHATALL";
    String currentTab = "الأصدقاء";

    int black = Color.rgb(14, 14, 16);
    int card = Color.rgb(31, 31, 34);
    int gold = Color.rgb(212, 175, 55);
    int white = Color.WHITE;
    int gray = Color.rgb(160, 160, 160);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(black);
        getWindow().setNavigationBarColor(black);

        rooms.add("الغرفة العامة");
        rooms.add("غرفة الأصدقاء");

        friends.add("SHBOT");
        friends.add("القلب لا يرحم ❤️");
        friends.add("MERCHANTS");
        friends.add("BAWA");
        friends.add("ALQOPTAN");

        showApp("الأصدقاء");
    }

    int dp(float value) {
        return (int)(value * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(8), dp(8), dp(8));
        return t;
    }

    TextView title(String value, int size) {
        TextView t = text(value, size, gold);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    void showApp(String tab) {
        currentTab = tab;

        main = vertical();
        main.setBackgroundColor(black);

        LinearLayout header = horizontal();
        header.setPadding(dp(12), dp(12), dp(12), dp(12));

        TextView menu = text("⋮", 27, gold);
        header.addView(menu);

        TextView logo = title("CHATALL", 25);
        logo.setGravity(Gravity.CENTER);
        header.addView(logo,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView notification = text("♧", 27, gold);
        header.addView(notification);

        TextView profile = text("♙", 27, gold);
        header.addView(profile);

        main.addView(header);

        ScrollView scroll = new ScrollView(this);
        content = vertical();
        content.setPadding(dp(12), dp(5), dp(12), dp(12));

        scroll.addView(content);

        main.addView(scroll,
            new LinearLayout.LayoutParams(0, 0, 1));

        bottom = horizontal();
        bottom.setBackgroundColor(Color.rgb(23, 23, 26));
        bottom.setPadding(0, dp(8), 0, dp(8));

        addNav("▣", "المتجر");
        addNav("♙", "الأصدقاء");
        addNav("▤", "الدردشات");
        addNav("●", "الغرف");

        main.addView(bottom);

        setContentView(main);

        if (tab.equals("الأصدقاء")) {
            showFriends();
        } else if (tab.equals("الغرف")) {
            showRooms();
        } else if (tab.equals("الدردشات")) {
            showChats();
        } else {
            showStore();
        }
    }

    void addNav(String icon, String name) {
        LinearLayout item = vertical();
        item.setGravity(Gravity.CENTER);

        int color = currentTab.equals(name) ? gold : gray;

        TextView symbol = text(icon, 25, color);
        TextView label = text(name, 12, color);

        item.addView(symbol);
        item.addView(label);

        bottom.addView(item,
            new LinearLayout.LayoutParams(0, -2, 1));

        item.setOnClickListener(v -> showApp(name));
    }

    void sectionTitle(String value) {
        TextView t = title(value, 24);
        t.setGravity(Gravity.RIGHT);
        t.setPadding(0, dp(10), dp(8), dp(15));
        content.addView(t);
    }

    void addCard(String avatar, String name,
                 String description, Runnable action) {

        LinearLayout row = horizontal();
        row.setBackground(shape(card, 20));
        row.setPadding(dp(12), dp(12), dp(12), dp(12));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, dp(88));

        params.setMargins(0, 0, 0, dp(10));

        TextView image = text(avatar, 22, black);
        image.setTypeface(null, Typeface.BOLD);
        image.setBackground(shape(gold, 100));

        row.addView(image,
            new LinearLayout.LayoutParams(dp(58), dp(58)));

        LinearLayout info = vertical();
        info.setGravity(Gravity.CENTER_VERTICAL);
        info.setPadding(dp(12), 0, dp(8), 0);

        TextView n = text(name, 17, white);
        n.setGravity(Gravity.RIGHT);
        n.setTypeface(null, Typeface.BOLD);

        TextView d = text(description, 13, gray);
        d.setGravity(Gravity.RIGHT);

        info.addView(n);
        info.addView(d);

        row.addView(info,
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView arrow = text("‹", 27, gold);
        row.addView(arrow);

        row.setOnClickListener(v -> action.run());

        content.addView(row, params);
    }

    void showFriends() {
        sectionTitle("الأصدقاء");

        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setHint("ابحث عن صديق...");
        search.setHintTextColor(gray);
        search.setTextColor(white);
        search.setPadding(dp(15), dp(8), dp(15), dp(8));
        search.setBackground(shape(card, 18));
        content.addView(search);

        Button add = makeButton("+ إضافة صديق");
        content.addView(add);

        add.setOnClickListener(v -> addFriend());

        for (String friend : new ArrayList<>(friends)) {
            addCard(
                friend.substring(0, 1),
                friend,
                "اضغط لفتح المحادثة",
                () -> openChat(friend)
            );
        }
    }

    void addFriend() {
        EditText input = new EditText(this);
        input.setHint("اسم الصديق");
        input.setTextColor(white);

        new AlertDialog.Builder(this)
            .setTitle("إضافة صديق")
            .setView(input)
            .setPositiveButton("إضافة", (d, w) -> {
                String name = input.getText().toString().trim();
                if (!name.isEmpty()) {
                    friends.add(name);
                    showApp("الأصدقاء");
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    void showRooms() {
        sectionTitle("غرف الدردشة");

        Button create = makeButton("+ إنشاء غرفة جديدة");
        content.addView(create);
        create.setOnClickListener(v -> createRoom());

        for (String room : new ArrayList<>(rooms)) {
            addCard("◉", room, "اضغط للدخول إلى الغرفة",
                () -> openRoom(room));
        }
    }

    void createRoom() {
        EditText input = new EditText(this);
        input.setHint("اسم الغرفة");
        input.setTextColor(Color.BLACK);

        new AlertDialog.Builder(this)
            .setTitle("إنشاء غرفة")
            .setView(input)
            .setPositiveButton("إنشاء", (d, w) -> {
                String name = input.getText().toString().trim();

                if (!name.isEmpty() && !rooms.contains(name)) {
                    rooms.add(name);
                    messages.put(name, new ArrayList<>());
                    showApp("الغرف");
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    void openRoom(String room) {
        openConversation(room);
    }

    void openChat(String friend) {
        openConversation(friend);
    }

    void openConversation(String name) {
        content.removeAllViews();
        sectionTitle(name);

        if (!messages.containsKey(name)) {
            messages.put(name, new ArrayList<>());
        }

        TextView conversation = text("", 16, white);
        conversation.setGravity(Gravity.RIGHT);
        conversation.setPadding(dp(12), dp(15), dp(12), dp(15));
        content.addView(conversation);

        for (String message : messages.get(name)) {
            conversation.append(message + "\n\n");
        }

        EditText input = new EditText(this);
        input.setHint("اكتب رسالتك...");
        input.setTextColor(white);
        input.setHintTextColor(gray);
        content.addView(input);

        Button send = makeButton("إرسال الرسالة");
        content.addView(send);

        send.setOnClickListener(v -> {
            String value = input.getText().toString().trim();

            if (!value.isEmpty()) {
                messages.get(name).add(username + ": " + value);
                openConversation(name);
            }
        });

        Button back = makeButton("رجوع");
        content.addView(back);

        back.setOnClickListener(v -> {
            showApp(rooms.contains(name) ? "الغرف" : "الأصدقاء");
        });
    }

    void showChats() {
        sectionTitle("الدردشات");

        if (friends.isEmpty()) {
            content.addView(text(
                "لا توجد محادثات حتى الآن", 17, gray));
        }

        for (String friend : friends) {
            addCard("✉", friend, "افتح المحادثة",
                () -> openChat(friend));
        }
    }

    void showStore() {
        sectionTitle("المتجر");

        addCard("★", "متجر CHATALL",
            "مرحباً بك في متجر التطبيق",
            () -> Toast.makeText(this,
                "المتجر قيد التطوير",
                Toast.LENGTH_SHORT).show());

        addCard("♛", "العضوية الذهبية",
            "قريباً المزيد من المميزات",
            () -> Toast.makeText(this,
                "قريباً",
                Toast.LENGTH_SHORT).show());
    }

    Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(gold);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(card));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, dp(8), 0, dp(8));
        b.setPadding(dp(8), dp(8), dp(8), dp(8));
        return b;
    }

    @Override
    public void onBackPressed() {
        showApp("الأصدقاء");
    }
}

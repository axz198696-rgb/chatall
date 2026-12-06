
package com.chatall.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends Activity {

    LinearLayout main;
    ArrayList<String> rooms = new ArrayList<>();
    ArrayList<String> friends = new ArrayList<>();
    HashMap<String, ArrayList<String>> messages = new HashMap<>();

    String username = "مستخدم CHATALL";
    int gold = Color.rgb(212, 175, 55);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        rooms.add("الغرفة العامة");
        rooms.add("غرفة الأصدقاء");

        showHome();
    }

    TextView makeText(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(gold);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 15, 12, 15);
        return t;
    }

    Button makeButton(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(75, 60, 25)
            )
        );
        return b;
    }

    void setup(String title) {
        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(20, 20, 20, 20);
        main.setBackgroundColor(Color.BLACK);

        ScrollView page = new ScrollView(this);
        page.addView(main);
        setContentView(page);

        main.addView(makeText(title, 27));
    }

    void addButton(String title, Runnable action) {
        Button b = makeButton(title);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        p.setMargins(0, 8, 0, 8);
        main.addView(b, p);

        b.setOnClickListener(v -> action.run());
    }

    void showHome() {
        setup("CHATALL");

        main.addView(makeText("مرحباً بك في CHATALL", 18));

        addButton("دخول إلى التطبيق", () -> showLogin());
        addButton("غرف الدردشة", () -> showRooms());
        addButton("الأصدقاء", () -> showFriends());
        addButton("الإعدادات", () -> showSettings());
    }

    void showLogin() {
        setup("تسجيل الدخول");

        EditText name = new EditText(this);
        name.setSingleLine(true);
        name.setHint("اكتب اسم المستخدم");
        name.setTextColor(Color.WHITE);
        name.setHintTextColor(Color.GRAY);
        main.addView(name);

        addButton("حفظ الاسم", () -> {
            String value = name.getText().toString().trim();

            if (!value.isEmpty()) {
                username = value;
                Toast.makeText(
                    this,
                    "تم حفظ الاسم",
                    Toast.LENGTH_SHORT
                ).show();
                showHome();
            } else {
                Toast.makeText(
                    this,
                    "اكتب اسمك أولاً",
                    Toast.LENGTH_SHORT
                ).show();
            }
        });

        addButton("رجوع", () -> showHome());
    }

    void showRooms() {
        setup("غرف الدردشة");

        addButton("إنشاء غرفة جديدة", () -> createRoom());

        for (String room : new ArrayList<>(rooms)) {
            addButton(room + " - دخول", () -> openRoom(room));
        }

        addButton("رجوع للرئيسية", () -> showHome());
    }

    void createRoom() {
        EditText input = new EditText(this);
        input.setHint("اسم الغرفة");
        input.setTextColor(Color.BLACK);

        new AlertDialog.Builder(this)
            .setTitle("إنشاء غرفة جديدة")
            .setView(input)
            .setPositiveButton("إنشاء", (dialog, which) -> {
                String name = input.getText().toString().trim();

                if (!name.isEmpty()) {
                    if (!rooms.contains(name)) {
                        rooms.add(name);
                        messages.put(name, new ArrayList<>());
                    }

                    showRooms();

                    Toast.makeText(
                        this,
                        "تم إنشاء الغرفة",
                        Toast.LENGTH_SHORT
                    ).show();
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    void openRoom(String room) {
        if (!messages.containsKey(room)) {
            messages.put(room, new ArrayList<>());
        }

        setup(room);

        TextView conversation = makeText("", 17);
        conversation.setGravity(Gravity.RIGHT);
        main.addView(conversation);

        for (String message : messages.get(room)) {
            conversation.append(message + "\n\n");
        }

        EditText input = new EditText(this);
        input.setHint("اكتب رسالتك هنا...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        main.addView(input);

        addButton("إرسال الرسالة", () -> {
            String value = input.getText().toString().trim();

            if (!value.isEmpty()) {
                String message = username + ": " + value;
                messages.get(room).add(message);
                openRoom(room);
            } else {
                Toast.makeText(
                    this,
                    "اكتب رسالة أولاً",
                    Toast.LENGTH_SHORT
                ).show();
            }
        });

        addButton("العودة إلى الغرف", () -> showRooms());
    }

    void showFriends() {
        setup("الأصدقاء");

        addButton("إضافة صديق", () -> {
            EditText input = new EditText(this);
            input.setHint("اسم الصديق");

            new AlertDialog.Builder(this)
                .setTitle("إضافة صديق")
                .setView(input)
                .setPositiveButton("إضافة", (dialog, which) -> {
                    String name = input.getText().toString().trim();

                    if (!name.isEmpty()) {
                        friends.add(name);
                        showFriends();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
        });

        if (friends.isEmpty()) {
            main.addView(
                makeText("لا يوجد أصدقاء حتى الآن", 17)
            );
        } else {
            for (String friend : friends) {
                main.addView(makeText(friend, 18));
            }
        }

        addButton("رجوع للرئيسية", () -> showHome());
    }

    void showSettings() {
        setup("الإعدادات");

        main.addView(
            makeText("اسم المستخدم: " + username, 18)
        );

        addButton("تغيير اسم المستخدم", () -> showLogin());
        addButton("رجوع للرئيسية", () -> showHome());
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}

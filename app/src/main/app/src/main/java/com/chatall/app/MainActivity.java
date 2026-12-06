
package com.chatall.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;
import java.util.ArrayList;

public class MainActivity extends Activity {

    LinearLayout main;
    ArrayList<String> rooms = new ArrayList<>();
    int gold = Color.rgb(212, 175, 55);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        rooms.add("الغرفة العامة");
        rooms.add("غرفة الأصدقاء");
        showHome();
    }

    TextView text(String value, int size) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(gold);
        t.setGravity(Gravity.CENTER);
        t.setPadding(12, 18, 12, 18);
        return t;
    }

    Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(65, 55, 25)
            )
        );
        return b;
    }

    void setup(String title) {
        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(20, 25, 20, 20);
        main.setBackgroundColor(Color.BLACK);
        setContentView(main);
        main.addView(text(title, 28));
    }

    void showHome() {
        setup("CHATALL");
        main.addView(text("غرف الدردشة", 22));

        Button create = button("إنشاء غرفة جديدة");
        main.addView(create);

        create.setOnClickListener(v -> {
            EditText input = new EditText(this);
            input.setHint("اسم الغرفة");
            new android.app.AlertDialog.Builder(this)
                .setTitle("إنشاء غرفة")
                .setView(input)
                .setPositiveButton("إنشاء", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        rooms.add(name);
                        showHome();
                    }
                })
                .setNegativeButton("إلغاء", null)
                .show();
        });

        for (String room : rooms) {
            Button b = button(room + " - دخول");
            main.addView(b);
            b.setOnClickListener(v -> openRoom(room));
        }
    }

    void openRoom(String room) {
        setup(room);
        LinearLayout messages = new LinearLayout(this);
        messages.setOrientation(LinearLayout.VERTICAL);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(messages);

        main.addView(scroll, new LinearLayout.LayoutParams(
            -1, 0, 1
        ));

        EditText input = new EditText(this);
        input.setHint("اكتب رسالتك...");
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(Color.GRAY);
        main.addView(input);

        Button send = button("إرسال");
        main.addView(send);

        send.setOnClickListener(v -> {
            String message = input.getText().toString().trim();
            if (!message.isEmpty()) {
                TextView item = text("أنت: " + message, 17);
                item.setGravity(Gravity.RIGHT);
                messages.addView(item);
                input.setText("");
                scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN));
            }
        });

        Button back = button("العودة إلى الغرف");
        main.addView(back);
        back.setOnClickListener(v -> showHome());
    }
}

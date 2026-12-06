
package com.chatall.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 40, 30, 40);
        layout.setBackgroundColor(Color.BLACK);

        TextView logo = new TextView(this);
        logo.setText("CHATALL");
        logo.setTextSize(38);
        logo.setTextColor(Color.rgb(212, 175, 55));
        logo.setGravity(Gravity.CENTER);
        layout.addView(logo);

        String[] names = {
            "دخول إلى التطبيق",
            "غرف الدردشة",
            "الأصدقاء",
            "الإعدادات"
        };

        for (String name : names) {
            Button button = new Button(this);
            button.setText(name);
            layout.addView(button);
        }
android.util.Log.d("CHATALL", "تم إنشاء الشاشة بنجاح");
        setContentView(layout);
    }
}
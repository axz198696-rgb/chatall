
package com.chatall.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.util.Log;

public class MainActivity extends Activity {

    private static final String TAG = "CHATALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            getWindow().setStatusBarColor(Color.BLACK);
            getWindow().setNavigationBarColor(Color.BLACK);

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
                button.setTextColor(Color.WHITE);

                button.setOnClickListener(v ->
                    Toast.makeText(
                        MainActivity.this,
                        name,
                        Toast.LENGTH_SHORT
                    ).show()
                );

                layout.addView(button);
            }

            setContentView(layout);

            Log.d(TAG, "CHATALL STARTED SUCCESSFULLY");

        } catch (Exception e) {
            Log.e(TAG, "STARTUP ERROR", e);

            Toast.makeText(
                this,
                "حدث خطأ أثناء تشغيل CHATALL",
                Toast.LENGTH_LONG
            ).show();
        }
    }
}



package com.chatall.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;

public class MainActivity extends Activity {

    LinearLayout main;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String username = "مستخدم CHATALL";

    int gold = Color.rgb(212, 175, 55);

    ArrayList<String> rooms = new ArrayList<>();
    ArrayList<String> friends = new ArrayList<>();
    HashMap<String, ArrayList<String>> messages = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        rooms.add("الغرفة العامة");
        rooms.add("غرفة الأصدقاء");

        if (auth.getCurrentUser() != null) {
            loadProfile();
        } else {
            showHome();
        }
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

    EditText makeInput(String hint, int type) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(Color.GRAY);
        e.setInputType(type);
        e.setSingleLine(true);
        e.setPadding(12, 12, 12, 12);
        e.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(gold)
        );
        return e;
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

        main.addView(makeText("مرحباً بك في CHATALL", 20));

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            main.addView(makeText("سجّل حسابك للبدء", 16));

            addButton("إنشاء حساب جديد", () -> showRegister());
            addButton("تسجيل الدخول", () -> showLogin());

        } else {
            main.addView(makeText("مرحباً " + username, 18));
            main.addView(makeText("الحساب: " + user.getEmail(), 13));

            addButton("غرف الدردشة", () -> showRooms());
            addButton("الأصدقاء", () -> showFriends());
            addButton("الإعدادات", () -> showSettings());
            addButton("تسجيل الخروج", () -> logout());
        }
    }

    void showRegister() {
        setup("إنشاء حساب جديد");

        EditText name = makeInput(
            "الاسم",
            InputType.TYPE_CLASS_TEXT
        );

        EditText email = makeInput(
            "البريد الإلكتروني",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText password = makeInput(
            "كلمة المرور - 6 أحرف على الأقل",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        main.addView(name);
        main.addView(email);
        main.addView(password);

        addButton("إنشاء الحساب", () -> {

            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (n.isEmpty() || e.isEmpty() || p.isEmpty()) {
                toast("يرجى تعبئة جميع البيانات");
                return;
            }

            if (p.length() < 6) {
                toast("كلمة المرور يجب أن تكون 6 أحرف على الأقل");
                return;
            }

            auth.createUserWithEmailAndPassword(e, p)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) {
                            toast("تعذر إنشاء الحساب");
                            return;
                        }

                        username = n;

                        Map<String, Object> profile = new HashMap<>();
                        profile.put("uid", user.getUid());
                        profile.put("name", n);
                        profile.put("email", e);
                        profile.put("createdAt",
                            FieldValue.serverTimestamp());

                        db.collection("users")
                            .document(user.getUid())
                            .set(profile)
                            .addOnSuccessListener(result -> {
                                toast("تم إنشاء حسابك بنجاح");
                                showHome();
                            })
                            .addOnFailureListener(error -> {
                                toast("تم إنشاء الحساب، لكن تعذر حفظ الملف الشخصي: "
                                    + error.getMessage());
                            });

                    } else {
                        toast("فشل إنشاء الحساب: "
                            + task.getException().getMessage());
                    }
                });
        });

        addButton("لدي حساب بالفعل", () -> showLogin());
        addButton("رجوع", () -> showHome());
    }

    void showLogin() {
        setup("تسجيل الدخول");

        EditText email = makeInput(
            "البريد الإلكتروني",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        );

        EditText password = makeInput(
            "كلمة المرور",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        main.addView(email);
        main.addView(password);

        addButton("دخول", () -> {

            String e = email.getText().toString().trim();
            String p = password.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("اكتب البريد وكلمة المرور");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {
                        toast("تم تسجيل الدخول");
                        loadProfile();
                    } else {
                        toast("تعذر تسجيل الدخول: "
                            + task.getException().getMessage());
                    }
                });
        });

        addButton("إنشاء حساب جديد", () -> showRegister());
        addButton("رجوع", () -> showHome());
    }

    void loadProfile() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showHome();
            return;
        }

        db.collection("users")
            .document(user.getUid())
            .get()
            .addOnSuccessListener(document -> {

                if (document.exists()) {
                    String savedName = document.getString("name");

                    if (savedName != null) {
                        username = savedName;
                    }
                }

                showHome();
            })
            .addOnFailureListener(error -> {
                toast("تعذر تحميل بيانات الحساب");
                showHome();
            });
    }

    void logout() {
        auth.signOut();
        username = "مستخدم CHATALL";
        toast("تم تسجيل الخروج");
        showHome();
    }

    boolean checkLogin() {
        if (auth.getCurrentUser() == null) {
            toast("يجب تسجيل الدخول أولاً");
            showHome();
            return false;
        }
        return true;
    }

    void showRooms() {
        if (!checkLogin()) return;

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

        new AlertDialog.Builder(this)
            .setTitle("إنشاء غرفة جديدة")
            .setView(input)
            .setPositiveButton("إنشاء", (dialog, which) -> {

                String name = input.getText().toString().trim();

                if (!name.isEmpty() && !rooms.contains(name)) {
                    rooms.add(name);
                    messages.put(name, new ArrayList<>());
                    showRooms();
                    toast("تم إنشاء الغرفة");
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    void openRoom(String room) {
        if (!checkLogin()) return;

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

        EditText input = makeInput(
            "اكتب رسالتك هنا...",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        main.addView(input);

        addButton("إرسال الرسالة", () -> {

            String value = input.getText().toString().trim();

            if (!value.isEmpty()) {
                String message = username + ": " + value;
                messages.get(room).add(message);
                openRoom(room);
            } else {
                toast("اكتب رسالة أولاً");
            }
        });

        addButton("العودة إلى الغرف", () -> showRooms());
    }

    void showFriends() {
        if (!checkLogin()) return;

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
            main.addView(makeText("لا يوجد أصدقاء حتى الآن", 17));
        } else {
            for (String friend : friends) {
                main.addView(makeText(friend, 18));
            }
        }

        addButton("رجوع للرئيسية", () -> showHome());
    }

    void showSettings() {
        if (!checkLogin()) return;

        setup("الإعدادات");

        main.addView(makeText("اسم المستخدم: " + username, 18));

        addButton("تسجيل الخروج", () -> logout());
        addButton("رجوع للرئيسية", () -> showHome());
    }

    void toast(String message) {
        Toast.makeText(
            this,
            message,
            Toast.LENGTH_LONG
        ).show();
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}

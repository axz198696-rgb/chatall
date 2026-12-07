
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
import com.google.firebase.firestore.*;

import java.util.HashMap;
import java.util.ArrayList;
import java.util.Map;

public class MainActivity extends Activity {

    LinearLayout main;
    LinearLayout roomsContainer;

    FirebaseAuth auth;
    FirebaseFirestore db;

    ListenerRegistration roomListener;
    ListenerRegistration messagesListener;

    String username = "مستخدم CHATALL";
    String currentRoomId = "";
    String currentRoomName = "";

    int gold = Color.rgb(212, 175, 55);

    ArrayList<String> friends = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() != null) {
            loadProfile();
        } else {
            showHome();
        }
    }

    void removeListeners() {
        if (roomListener != null) {
            roomListener.remove();
            roomListener = null;
        }

        if (messagesListener != null) {
            messagesListener.remove();
            messagesListener = null;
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
        removeListeners();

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
        addButtonTo(main, title, action);
    }

    void addButtonTo(
        LinearLayout parent,
        String title,
        Runnable action
    ) {
        Button b = makeButton(title);

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );

        p.setMargins(0, 8, 0, 8);
        parent.addView(b, p);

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

            addButton("غرف الدردشة العامة", () -> showRooms());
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
                                toast("تم إنشاء الحساب بنجاح");
                                showHome();
                            })
                            .addOnFailureListener(error -> {
                                toast("تعذر حفظ الملف الشخصي: "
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
        removeListeners();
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

    // عرض الغرف العامة من Firestore

    void showRooms() {
        if (!checkLogin()) return;

        setup("غرف الدردشة العامة");

        addButton("إنشاء غرفة جديدة", () -> createRoom());

        roomsContainer = new LinearLayout(this);
        roomsContainer.setOrientation(LinearLayout.VERTICAL);
        main.addView(roomsContainer);

        addButton("رجوع للرئيسية", () -> showHome());

        roomListener = db.collection("rooms")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener((snapshot, error) -> {

                if (error != null) {
                    toast("تعذر تحميل الغرف: " + error.getMessage());
                    return;
                }

                roomsContainer.removeAllViews();

                if (snapshot == null || snapshot.isEmpty()) {
                    roomsContainer.addView(
                        makeText("لا توجد غرف حالياً، أنشئ أول غرفة", 17)
                    );
                    return;
                }

                for (DocumentSnapshot document : snapshot.getDocuments()) {

                    String roomId = document.getId();
                    String roomName = document.getString("name");

                    if (roomName == null) continue;

                    addButtonTo(
                        roomsContainer,
                        roomName + " - دخول",
                        () -> openRoom(roomId, roomName)
                    );
                }
            });
    }

    // إنشاء غرفة مشتركة على الإنترنت

    void createRoom() {
        if (!checkLogin()) return;

        EditText input = makeInput(
            "اسم الغرفة",
            InputType.TYPE_CLASS_TEXT
        );

        new AlertDialog.Builder(this)
            .setTitle("إنشاء غرفة عامة")
            .setView(input)
            .setPositiveButton("إنشاء", (dialog, which) -> {

                String name = input.getText().toString().trim();

                if (name.isEmpty()) {
                    toast("اكتب اسم الغرفة");
                    return;
                }

                if (name.length() > 40) {
                    toast("اسم الغرفة طويل جداً");
                    return;
                }

                FirebaseUser user = auth.getCurrentUser();

                if (user == null) return;

                Map<String, Object> room = new HashMap<>();

                room.put("name", name);
                room.put("createdBy", user.getUid());
                room.put("createdAt",
                    FieldValue.serverTimestamp());

                db.collection("rooms")
                    .add(room)
                    .addOnSuccessListener(reference -> {
                        toast("تم إنشاء الغرفة على الإنترنت");
                    })
                    .addOnFailureListener(error -> {
                        toast("تعذر إنشاء الغرفة: "
                            + error.getMessage());
                    });
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    // فتح غرفة والاستماع إلى الرسائل مباشرة

    void openRoom(String roomId, String roomName) {
        if (!checkLogin()) return;

        currentRoomId = roomId;
        currentRoomName = roomName;

        setup(roomName);

        TextView conversation = makeText("", 16);
        conversation.setGravity(Gravity.RIGHT);
        conversation.setTextColor(Color.WHITE);

        main.addView(conversation);

        EditText input = makeInput(
            "اكتب رسالتك هنا...",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        main.addView(input);

        addButton("إرسال الرسالة", () -> {

            String value = input.getText().toString().trim();

            FirebaseUser user = auth.getCurrentUser();

            if (user == null) {
                toast("يجب تسجيل الدخول");
                return;
            }

            if (value.isEmpty()) {
                toast("اكتب رسالة أولاً");
                return;
            }

            if (value.length() > 2000) {
                toast("الرسالة طويلة جداً");
                return;
            }

            Map<String, Object> message = new HashMap<>();

            message.put("text", value);
            message.put("senderUid", user.getUid());
            message.put("senderName", username);
            message.put("createdAt",
                FieldValue.serverTimestamp());

            db.collection("rooms")
                .document(roomId)
                .collection("messages")
                .add(message)
                .addOnSuccessListener(reference -> {
                    input.setText("");
                })
                .addOnFailureListener(error -> {
                    toast("تعذر إرسال الرسالة: "
                        + error.getMessage());
                });
        });

        addButton("BOOST للغرفة", () -> showBoostInfo());

        addButton("العودة إلى الغرف", () -> showRooms());

        messagesListener = db.collection("rooms")
            .document(roomId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener((snapshot, error) -> {

                if (error != null) {
                    toast("تعذر تحميل الرسائل: " + error.getMessage());
                    return;
                }

                if (snapshot == null) return;

                StringBuilder result = new StringBuilder();

                for (DocumentSnapshot document :
                    snapshot.getDocuments()) {

                    String sender = document.getString("senderName");
                    String text = document.getString("text");

                    if (sender == null) sender = "مستخدم";
                    if (text == null) text = "";

                    result.append(sender)
                        .append(":\n")
                        .append(text)
                        .append("\n\n");
                }

                if (result.length() == 0) {
                    result.append("مرحباً بك في الغرفة، ابدأ المحادثة!");
                }

                conversation.setText(result.toString());
            });
    }

    // واجهة BOOST المبدئية

    void showBoostInfo() {
        new AlertDialog.Builder(this)
            .setTitle("CHATALL BOOST")
            .setMessage(
                "نظام BOOST قيد التجهيز.\n\n" +
                "سيتيح لك دعم الغرف ورفع ترتيبها " +
                "باستخدام النقاط المجانية أو النقاط الإضافية.\n\n" +
                "سيتم تفعيل الرصيد والعمليات بعد تجهيز " +
                "نظام الحماية الخاص بالنقاط."
            )
            .setPositiveButton("حسناً", null)
            .show();
    }

    void showFriends() {
        if (!checkLogin()) return;

        setup("الأصدقاء");

        addButton("إضافة صديق", () -> {

            EditText input = makeInput(
                "اسم الصديق",
                InputType.TYPE_CLASS_TEXT
            );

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
    protected void onDestroy() {
        removeListeners();
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        showHome();
    }
}

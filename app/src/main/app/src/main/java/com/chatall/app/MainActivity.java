
package com.chatall.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.widget.*;
import android.view.View;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private LinearLayout root, content;

    private String username = "مستخدم CHATALL";
    private String currentRoomId = "";

    private int black = Color.rgb(12, 12, 14);
    private int card = Color.rgb(29, 29, 33);
    private int gold = Color.rgb(212, 175, 55);
    private int white = Color.WHITE;
    private int gray = Color.LTGRAY;

    private ListenerRegistration roomListener;
    private ListenerRegistration messageListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(black);
        getWindow().setNavigationBarColor(black);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (auth.getCurrentUser() == null) {
            showWelcome();
        } else {
            loadProfile();
        }
    }

    private int dp(int n) {
        return (int) (n * getResources()
                .getDisplayMetrics().density);
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(8), dp(8), dp(8));
        return t;
    }

    private TextView heading(String value) {
        TextView t = text(value, 25, gold);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private EditText field(String hint, boolean password) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(white);
        e.setHintTextColor(gray);
        e.setSingleLine(true);
        e.setPadding(dp(15), dp(10), dp(15), dp(10));
        e.setBackground(shape(card, 15));

        if (password) {
            e.setInputType(129);
        }

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(7), 0, dp(7));
        e.setLayoutParams(p);

        return e;
    }

    private Button button(String value, Runnable action) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextColor(gold);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(card));

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(6), 0, dp(6));
        b.setLayoutParams(p);
        b.setOnClickListener(v -> action.run());

        return b;
    }

    private void base(String title) {
        root = vertical();
        root.setBackgroundColor(black);
        root.setPadding(dp(18), dp(15), dp(18), dp(15));

        TextView logo = heading("CHATALL");
        root.addView(logo);

        TextView line = text(title, 19, white);
        root.addView(line);

        ScrollView scroll = new ScrollView(this);
        content = vertical();
        content.setPadding(0, dp(10), 0, dp(20));

        scroll.addView(content);

        root.addView(scroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(root);
    }

    private void showWelcome() {
        base("مرحباً بك في عالم الدردشة");

        content.addView(text(
                "تواصل مع أصدقائك في CHATALL",
                17, gray));

        content.addView(button("إنشاء حساب جديد",
                () -> showRegister()));

        content.addView(button("تسجيل الدخول",
                () -> showLogin()));
    }

    private void showRegister() {
        base("إنشاء حساب جديد");

        EditText name = field("اسم المستخدم", false);
        EditText email = field("البريد الإلكتروني", false);
        email.setInputType(33);

        EditText pass = field("كلمة المرور", true);

        content.addView(name);
        content.addView(email);
        content.addView(pass);

        content.addView(button("إنشاء الحساب", () -> {

            String n = name.getText().toString().trim();
            String e = email.getText().toString().trim();
            String p = pass.getText().toString();

            if (n.isEmpty() || e.isEmpty() || p.length() < 6) {
                toast("أدخل البيانات بشكل صحيح، وكلمة المرور 6 أحرف على الأقل");
                return;
            }

            auth.createUserWithEmailAndPassword(e, p)
                    .addOnSuccessListener(result -> {

                        FirebaseUser user = auth.getCurrentUser();

                        if (user == null) return;

                        Map<String, Object> data = new HashMap<>();
                        data.put("uid", user.getUid());
                        data.put("name", n);
                        data.put("email", e);
                        data.put("createdAt",
                                FieldValue.serverTimestamp());

                        db.collection("users")
                                .document(user.getUid())
                                .set(data)
                                .addOnSuccessListener(v -> {
                                    username = n;
                                    showHome();
                                })
                                .addOnFailureListener(err ->
                                        toast("تعذر حفظ بيانات الحساب"));

                    })
                    .addOnFailureListener(err ->
                            toast("فشل إنشاء الحساب: " + err.getMessage()));
        }));

        content.addView(button("رجوع",
                () -> showWelcome()));
    }

    private void showLogin() {
        base("تسجيل الدخول");

        EditText email = field("البريد الإلكتروني", false);
        email.setInputType(33);

        EditText pass = field("كلمة المرور", true);

        content.addView(email);
        content.addView(pass);

        content.addView(button("دخول", () -> {

            String e = email.getText().toString().trim();
            String p = pass.getText().toString();

            if (e.isEmpty() || p.isEmpty()) {
                toast("أدخل البريد وكلمة المرور");
                return;
            }

            auth.signInWithEmailAndPassword(e, p)
                    .addOnSuccessListener(result -> loadProfile())
                    .addOnFailureListener(err ->
                            toast("بيانات الدخول غير صحيحة أو حدث خطأ"));

        }));

        content.addView(button("رجوع",
                () -> showWelcome()));
    }

    private void loadProfile() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showWelcome();
            return;
        }

        db.collection("users")
                .document(user.getUid())
                .get()
                .addOnSuccessListener(doc -> {

                    if (doc.exists() &&
                            doc.getString("name") != null) {
                        username = doc.getString("name");
                    } else {
                        username = user.getEmail();
                    }

                    showHome();
                })
                .addOnFailureListener(e -> {
                    username = user.getEmail();
                    showHome();
                });
    }
private void showHome() {
    if (auth.getCurrentUser() == null) {
        showWelcome();
        return;
    }

    base("CHATALL");

    content.addView(text(
            "CHATALL",
            32, gold
    ));

    content.addView(text(
            "أهلاً بك يا " + username,
            21, gold
    ));

    content.addView(text(
            "عالمك للدردشة والتواصل",
            15, gray
    ));

    content.addView(text(
            "استكشف التطبيق",
            19, gold
    ));

    // الصف الأول
    LinearLayout row1 = new LinearLayout(this);
    row1.setOrientation(LinearLayout.HORIZONTAL);

    row1.addView(
            button("◉ غرف الدردشة",
                    () -> showRooms()),
            new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            )
    );

    row1.addView(
            button("♙ الأصدقاء",
                    () -> showFriends()),
            new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            )
    );

    content.addView(row1);

    // الصف الثاني
    LinearLayout row2 = new LinearLayout(this);
    row2.setOrientation(LinearLayout.HORIZONTAL);

    row2.addView(
            button("♧ الملف الشخصي",
                    () -> showSettings()),
            new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            )
    );

    row2.addView(
            button("⚙ الإعدادات",
                    () -> showSettings()),
            new LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1
            )
    );

    content.addView(row2);

    content.addView(text(
            "نتمنى لك وقتاً ممتعاً في CHATALL",
            14, gray
    ));

    content.addView(button(
            "تسجيل الخروج",
            () -> logout()
    ));
}() -> showHome()));

        if (roomListener != null) {
            roomListener.remove();
            roomListener = null;
        }

        roomListener = db.collection("rooms")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null) {
                        toast("تعذر تحميل الغرف");
                        return;
                    }

                    if (snapshot == null) return;

                    roomList.removeAllViews();

                    if (snapshot.isEmpty()) {
                        roomList.addView(text(
                                "لا توجد غرف حالياً",
                                15, gray));
                    }

                    for (DocumentSnapshot doc :
                            snapshot.getDocuments()) {

                        final String id = doc.getId();

                        String roomTitle = doc.getString("name");

                        if (roomTitle == null) {
                            roomTitle = "غرفة";
                        }

                        final String selectedRoom = roomTitle;

                        roomList.addView(button(
                                "◉  " + selectedRoom,
                                () -> openRoom(id, selectedRoom)));
                    }
                });
    }

    private void createRoom() {
        EditText input = field("اسم الغرفة", false);

        new AlertDialog.Builder(this)
                .setTitle("إنشاء غرفة جديدة")
                .setView(input)
                .setPositiveButton("إنشاء", (d, w) -> {

                    String name = input.getText()
                            .toString().trim();

                    if (name.isEmpty()) {
                        toast("اكتب اسم الغرفة");
                        return;
                    }

                    FirebaseUser user = auth.getCurrentUser();

                    if (user == null) return;

                    Map<String, Object> room = new HashMap<>();
                    room.put("name", name);
                    room.put("createdBy", user.getUid());
                    room.put("createdByName", username);
                    room.put("createdAt",
                            FieldValue.serverTimestamp());

                    db.collection("rooms")
                            .add(room)
                            .addOnSuccessListener(ref -> {
                                toast("تم إنشاء الغرفة");
                                openRoom(ref.getId(), name);
                            })
                            .addOnFailureListener(e ->
                                    toast("تعذر إنشاء الغرفة"));
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void openRoom(String roomId, String roomName) {
        currentRoomId = roomId;

        base(roomName);

        TextView messages = text("", 15, white);
        messages.setGravity(Gravity.RIGHT | Gravity.TOP);
        content.addView(messages);

        EditText input = field("اكتب رسالتك هنا...", false);
        content.addView(input);

        content.addView(button("إرسال الرسالة", () -> {

            String value = input.getText().toString().trim();
            FirebaseUser user = auth.getCurrentUser();

            if (value.isEmpty() || user == null) return;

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
                    .addOnSuccessListener(ref -> input.setText(""))
                    .addOnFailureListener(e ->
                            toast("تعذر إرسال الرسالة"));
        }));

        content.addView(button("رجوع إلى الغرف",
                () -> showRooms()));

        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }

        messageListener = db.collection("rooms")
                .document(roomId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snapshot, error) -> {

                    if (error != null || snapshot == null) return;

                    StringBuilder all = new StringBuilder();

                    for (DocumentSnapshot doc :
                            snapshot.getDocuments()) {

                        String sender = doc.getString("senderName");
                        String value = doc.getString("text");

                        all.append(sender == null ?
                                "مستخدم" : sender);

                        all.append(":\n");

                        all.append(value == null ?
                                "" : value);

                        all.append("\n\n");
                    }

                    messages.setText(all.toString());
                });
    }

    private void showFriends() {
        base("الأصدقاء");

        content.addView(text(
                "سيتم تطوير البحث عن الأصدقاء والمحادثات الخاصة في المرحلة التالية",
                16, gray));

        content.addView(button("رجوع",
                () -> showHome()));
    }

    private void showSettings() {
        base("الملف الشخصي والإعدادات");

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            content.addView(text(
                    "الاسم: " + username,
                    17, white));

            content.addView(text(
                    "البريد: " + user.getEmail(),
                    14, gray));
        }

        content.addView(button("تسجيل الخروج",
                () -> logout()));

        content.addView(button("رجوع",
                () -> showHome()));
    }

    private void logout() {
        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }

        if (roomListener != null) {
            roomListener.remove();
            roomListener = null;
        }

        auth.signOut();

        username = "مستخدم CHATALL";
        showWelcome();
    }

    private void toast(String value) {
        Toast.makeText(this, value,
                Toast.LENGTH_LONG).show();
    }

    @Override
    public void onBackPressed() {
        if (auth.getCurrentUser() == null) {
            showWelcome();
        } else {
            showHome();
        }
    }

    @Override
    protected void onDestroy() {
        if (messageListener != null) {
            messageListener.remove();
        }

        if (roomListener != null) {
            roomListener.remove();
        }

        super.onDestroy();
    }
}

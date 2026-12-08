
package com.chatall.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;
import com.google.firebase.Timestamp;

import java.util.HashMap;
import java.util.Map;

public class MainActivity extends Activity {

    private FirebaseAuth auth;
    private FirebaseFirestore db;

    private LinearLayout root, content;
    private ScrollView pageScroll;

    private String username = "مستخدم CHATALL";
    private String currentRoomId = "";

    private final int black = Color.rgb(12, 12, 14);
    private final int card = Color.rgb(29, 29, 33);
    private final int gold = Color.rgb(212, 175, 55);
    private final int white = Color.WHITE;
    private final int gray = Color.LTGRAY;
    private final int darkGold = Color.rgb(95, 75, 30);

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
        d.setStroke(dp(1), darkGold);
        return d;
    }

    private LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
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
        TextView t = text(value, 27, gold);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    private EditText field(String hint, boolean password) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(white);
        e.setHintTextColor(gray);
        e.setSingleLine(true);
        e.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        e.setPadding(dp(15), dp(10), dp(15), dp(10));
        e.setBackground(shape(card, 15));

        if (password) e.setInputType(129);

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
        b.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(5), 0, dp(5));
        b.setLayoutParams(p);

        return b;
    }

    private LinearLayout makeCard() {
        LinearLayout box = vertical();
        box.setPadding(dp(12), dp(12), dp(12), dp(12));
        box.setBackground(shape(card, 17));
        box.setElevation(dp(2));
        return box;
    }

    // واجهة الصفحات مع شريط التنقل السفلي
    private void base(String title, boolean showNavigation) {

        root = vertical();
        root.setBackgroundColor(black);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        root.setPadding(dp(14), dp(8), dp(14), 0);

        TextView logo = heading("CHATALL");
        root.addView(logo);

        TextView pageTitle = text(title, 18, white);
        pageTitle.setTypeface(null, Typeface.BOLD);
        root.addView(pageTitle);

        View divider = new View(this);
        divider.setBackgroundColor(gold);

        LinearLayout.LayoutParams dividerParams =
                new LinearLayout.LayoutParams(-1, dp(1));

        dividerParams.setMargins(0, dp(5), 0, dp(8));
        root.addView(divider, dividerParams);

        pageScroll = new ScrollView(this);
        pageScroll.setFillViewport(true);

        content = vertical();
        content.setPadding(0, dp(5), 0, dp(12));
        pageScroll.addView(content);

        root.addView(pageScroll,
                new LinearLayout.LayoutParams(-1, 0, 1));

        if (showNavigation) {
            addBottomNavigation();
        }

        setContentView(root);
    }

    // شريط التنقل السفلي
    private void addBottomNavigation() {

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        nav.setGravity(Gravity.CENTER);
        nav.setPadding(0, dp(5), 0, dp(5));
        nav.setBackground(shape(Color.rgb(20, 20, 23), 15));

        addNavItem(nav, "⌂", "الرئيسية", () -> showHome());
        addNavItem(nav, "◉", "الغرف", () -> showRooms());
        addNavItem(nav, "♙", "الأصدقاء", () -> showFriends());
        addNavItem(nav, "★", "المتجر", () ->
                showSimplePage("المتجر", "قسم المتجر قيد التجهيز"));
        addNavItem(nav, "⚙", "حسابي", () -> showSettings());

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, dp(65));

        p.setMargins(0, dp(5), 0, dp(7));
        root.addView(nav, p);
    }

    private void addNavItem(
            LinearLayout nav,
            String icon,
            String title,
            Runnable action) {

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER);
        item.setClickable(true);
        item.setBackgroundResource(
                android.R.drawable.list_selector_background);

        TextView symbol = text(icon, 23, gold);
        TextView label = text(title, 10, white);

        item.addView(symbol);
        item.addView(label);
        item.setOnClickListener(v -> action.run());

        nav.addView(item,
                new LinearLayout.LayoutParams(0, -1, 1));
    }

    private void showWelcome() {
        base("مرحباً بك في عالم الدردشة", false);

        content.addView(text(
                "تواصل مع أصدقائك في CHATALL",
                18, gray));

        content.addView(button("إنشاء حساب جديد",
                () -> showRegister()));

        content.addView(button("تسجيل الدخول",
                () -> showLogin()));
    }

    private void showRegister() {
        base("إنشاء حساب جديد", false);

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
                toast("أدخل البيانات بشكل صحيح");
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
                            toast("فشل إنشاء الحساب: " +
                                    err.getMessage()));
        }));

        content.addView(button("رجوع",
                () -> showWelcome()));
    }

    private void showLogin() {
        base("تسجيل الدخول", false);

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
                            toast("بيانات الدخول غير صحيحة"));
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

        base("الرئيسية", true);

        content.addView(text(
                "أهلاً بك يا " + username,
                22, gold));

        content.addView(text(
                "عالمك للدردشة والتواصل",
                15, gray));

        addHomeCard("◉", "غرف الدردشة",
                "اكتشف الغرف العامة",
                () -> showRooms());

        addHomeCard("♙", "الأصدقاء",
                "تواصل مع أصدقائك",
                () -> showFriends());

        addHomeCard("★", "المتجر",
                "النقاط والمميزات",
                () -> showSimplePage(
                        "المتجر", "قسم المتجر قيد التجهيز"));

        addHomeCard("⚙", "الإعدادات",
                "إدارة حسابك",
                () -> showSettings());

        content.addView(text(
                "نتمنى لك وقتاً ممتعاً في CHATALL",
                14, gray));
    }

    private void addHomeCard(
            String icon,
            String title,
            String subtitle,
            Runnable action) {

        LinearLayout box = makeCard();

        TextView symbol = text(icon, 29, gold);
        TextView name = text(title, 17, white);
        name.setTypeface(null, Typeface.BOLD);
        TextView info = text(subtitle, 12, gray);

        box.addView(symbol);
        box.addView(name);
        box.addView(info);

        box.setOnClickListener(v -> action.run());

        LinearLayout.LayoutParams p =
                new LinearLayout.LayoutParams(-1, -2);

        p.setMargins(0, dp(6), 0, dp(6));
        content.addView(box, p);
    }

    // صفحة الغرف
    private void showRooms() {
        base("غرف الدردشة العامة", true);

        content.addView(text(
                "اختر غرفة وابدأ المحادثة",
                14, gray));

        content.addView(button("+ إنشاء غرفة جديدة",
                () -> createRoom()));

        final LinearLayout roomList = vertical();
        content.addView(roomList);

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
                        if (roomTitle == null) roomTitle = "غرفة";

                        String creator =
                                doc.getString("createdByName");

                        if (creator == null) creator = "غير معروف";

                        String finalTitle = roomTitle;

                        LinearLayout roomCard = makeCard();

                        TextView roomName =
                                text("◉  " + roomTitle, 18, gold);
                        roomName.setTypeface(null, Typeface.BOLD);

                        TextView roomInfo =
                                text("صانع الغرفة: " + creator,
                                        13, gray);

                        TextView roomLimit =
                                text("الحد الأقصى: 25 شخصاً",
                                        12, gray);

                        roomCard.addView(roomName);
                        roomCard.addView(roomInfo);
                        roomCard.addView(roomLimit);

                        Button enter = button("دخول الغرفة",
                                () -> openRoom(id, finalTitle));

                        roomCard.addView(enter);

                        LinearLayout.LayoutParams p =
                                new LinearLayout.LayoutParams(
                                        -1, -2);

                        p.setMargins(0, dp(6), 0, dp(6));
                        roomList.addView(roomCard, p);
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
                    room.put("capacity", 25);
                    
room.put("creatorUid", user.getUid());
room.put("creatorRole", "ROOM_CREATOR");
room.put("ownerUid", user.getUid());
room.put("ownerRole", "OWNER");
room.put("isLocked", false);
room.put("admins", new java.util.ArrayList<String>());
room.put("members", java.util.Arrays.asList(user.getUid()));
room.put("bannedUsers", new java.util.ArrayList<String>());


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

    // صفحة المحادثة داخل الغرفة
    private void openRoom(String roomId, String roomName) {

        FirebaseUser user = auth.getCurrentUser();

        if (user == null) {
            showWelcome();
            return;
        }

        currentRoomId = roomId;

        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }

        base(roomName, false);

        TextView roomHeader = text(
                "مرحباً بك في " + roomName,
                16, gold);

        content.addView(roomHeader);

        TextView messages = text(
                "جارٍ تحميل الرسائل...",
                15, white);

        messages.setGravity(Gravity.RIGHT | Gravity.TOP);
        messages.setPadding(dp(12), dp(12), dp(12), dp(12));
        messages.setBackground(shape(card, 15));

        LinearLayout.LayoutParams messageParams =
                new LinearLayout.LayoutParams(-1, -2);

        messageParams.weight = 1;
        messageParams.setMargins(0, dp(5), 0, dp(10));

        content.addView(messages, messageParams);

        EditText input = field("اكتب رسالتك هنا...", false);
        content.addView(input);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        Button emoji = new Button(this);
        emoji.setText("😊");
        emoji.setTextSize(18);
        emoji.setAllCaps(false);
        emoji.setTextColor(gold);
        emoji.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(card));

        emoji.setOnClickListener(v -> {
            input.append(" 😊");
        });

        Button send = new Button(this);
        send.setText("إرسال");
        send.setTextColor(gold);
        send.setAllCaps(false);
        send.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(card));

        send.setOnClickListener(v -> {

            String value = input.getText().toString().trim();
            FirebaseUser currentUser = auth.getCurrentUser();

            if (value.isEmpty() || currentUser == null) return;

            Map<String, Object> message = new HashMap<>();
            message.put("text", value);
            message.put("senderUid", currentUser.getUid());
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
        });

        actions.addView(emoji,
                new LinearLayout.LayoutParams(0, -2, 1));

        actions.addView(send,
                new LinearLayout.LayoutParams(0, -2, 2));

        content.addView(actions);

        content.addView(button("خروج من الغرفة",
                () -> exitRoom()));

        db.collection("users")
                .document(user.getUid())
                .collection("roomState")
                .document(roomId)
                .get()
                .addOnSuccessListener(state -> {

                    if (!roomId.equals(currentRoomId)) return;

                    Timestamp lastExit =
                            state.getTimestamp("lastClearedAt");

                    Query query = db.collection("rooms")
                            .document(roomId)
                            .collection("messages");

                    if (lastExit != null) {
                        query = query.whereGreaterThan(
                                "createdAt", lastExit);
                    }

                    query = query.orderBy(
                            "createdAt",
                            Query.Direction.ASCENDING);

                    messageListener = query.addSnapshotListener(
                            (snapshot, error) -> {

                                if (!roomId.equals(currentRoomId)) return;

                                if (error != null || snapshot == null) {
                                    messages.setText(
                                            "تعذر تحميل الرسائل");
                                    return;
                                }

                                StringBuilder all =
                                        new StringBuilder();

                                if (snapshot.isEmpty()) {
                                    all.append(
                                            "لا توجد رسائل جديدة");
                                }

                                for (DocumentSnapshot doc :
                                        snapshot.getDocuments()) {

                                    String sender =
                                            doc.getString("senderName");

                                    String value =
                                            doc.getString("text");

                                    all.append("◆ ")
                                            .append(sender == null ?
                                                    "مستخدم" : sender)
                                            .append("\n");

                                    all.append(value == null ?
                                            "" : value);

                                    all.append("\n\n");
                                }

                                messages.setText(all.toString());
                            });
                })
                .addOnFailureListener(e -> {
                    if (roomId.equals(currentRoomId)) {
                        messages.setText(
                                "تعذر تحميل إعدادات الرسائل");
                    }
                });
    }

    private void exitRoom() {
        FirebaseUser user = auth.getCurrentUser();

        if (user == null || currentRoomId.isEmpty()) {
            showRooms();
            return;
        }

        final String leavingRoomId = currentRoomId;

        if (messageListener != null) {
            messageListener.remove();
            messageListener = null;
        }

        currentRoomId = "";

        Map<String, Object> state = new HashMap<>();
        state.put("lastClearedAt",
                FieldValue.serverTimestamp());

        db.collection("users")
                .document(user.getUid())
                .collection("roomState")
                .document(leavingRoomId)
                .set(state)
                .addOnSuccessListener(v -> {
                    toast("تم الخروج من الغرفة");
                    showRooms();
                })
                .addOnFailureListener(e -> {
                    toast("تعذر حفظ وقت الخروج");
                    showRooms();
                });
    }

    private void showFriends() {
        base("الأصدقاء", true);

        content.addView(text(
                "قسم الأصدقاء والمحادثات الخاصة",
                17, gold));

        content.addView(text(
                "سيتم تجهيز البحث عن الأصدقاء والمحادثات الخاصة في المرحلة القادمة",
                14, gray));
    }

    private void showSettings() {
        base("حسابي والإعدادات", true);

        FirebaseUser user = auth.getCurrentUser();

        if (user != null) {
            content.addView(text(
                    "اسم المستخدم: " + username,
                    17, white));

            content.addView(text(
                    "البريد الإلكتروني: " + user.getEmail(),
                    14, gray));
        }

        content.addView(button("تسجيل الخروج",
                () -> logout()));
    }

    private void showSimplePage(String title, String message) {
        base(title, true);
        content.addView(text(message, 16, gray));
    }

    private void logout() {
        currentRoomId = "";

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
        if (!currentRoomId.isEmpty()) {
            exitRoom();
        } else if (auth.getCurrentUser() == null) {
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

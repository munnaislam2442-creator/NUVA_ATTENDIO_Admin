package com.nuva.attendio;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.os.*;
import android.text.InputType;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    int blue = 0xff0755c9, green = 0xff16a34a, dark = 0xff1e293b, red = 0xffdc2626;
    LinearLayout root;
    String currentScreen = "home";

    final String[] STATUS_OPTIONS = {"Present", "Absent", "Leave", "Half Day"};
    final String[] PAYMENT_METHODS = {"বিকাশ", "নগদ", "রকেট", "উপায়", "ক্যাশ", "অন্যান্য"};

    static class Employee {
        String id, name, role, state;
        int salary, otRate;
        Employee(String id, String name, String role, String state, int salary, int otRate) {
            this.id = id; this.name = name; this.role = role;
            this.state = state; this.salary = salary; this.otRate = otRate;
        }
    }

    static class AttLog {
        String empId, empName, date, status, inTime, outTime;
        boolean isFriday;
        int workMins, otMins;
        AttLog(String empId, String empName, String date, String status, String inTime, String outTime, boolean isFriday, int workMins, int otMins) {
            this.empId = empId; this.empName = empName; this.date = date;
            this.status = status; this.inTime = inTime; this.outTime = outTime;
            this.isFriday = isFriday; this.workMins = workMins; this.otMins = otMins;
        }
    }

    static class AdvLog {
        String empId, empName, date, reason, fromWhom, method;
        int amount;
        AdvLog(String empId, String empName, String date, int amount, String reason, String fromWhom, String method) {
            this.empId = empId; this.empName = empName; this.date = date;
            this.amount = amount; this.reason = reason; this.fromWhom = fromWhom; this.method = method;
        }
    }

    ArrayList<Employee> employees = new ArrayList<>();
    ArrayList<AttLog> attLogs = new ArrayList<>();
    ArrayList<AdvLog> advLogs = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        loadData();
        home();
    }

    @Override
    public void onBackPressed() {
        if (!"home".equals(currentScreen)) {
            home();
        } else {
            super.onBackPressed();
        }
    }

    String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    boolean isTodayFriday() {
        return Calendar.getInstance().get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY;
    }

    String fmtTime(int h, int m) {
        return String.format(Locale.US, "%02d:%02d", h, m);
    }

    String fmtHours(int mins) {
        return (mins / 60) + " ঘ. " + (mins % 60) + " মি.";
    }

    void loadDefaultData() {
        employees.clear(); attLogs.clear(); advLogs.clear();
        employees.add(new Employee("e1", "রাফিউল ইসলাম", "সহকারী কর্মী", "Present", 15000, 80));
        employees.add(new Employee("e2", "মোঃ হাসান আলী", "অফিস সহকারী", "Absent", 18000, 100));
        employees.add(new Employee("e3", "সাবিনা আক্তার", "অপারেটর", "Leave", 16000, 90));
        advLogs.add(new AdvLog("e2", "মোঃ হাসান আলী", today(), 500, "ব্যক্তিগত প্রয়োজন", "ম্যানেজার", "বিকাশ"));
        saveData();
    }

    String exportJsonString() {
        try {
            JSONObject rootObj = new JSONObject();
            JSONArray eArr = new JSONArray();
            for (Employee e : employees) {
                JSONObject o = new JSONObject();
                o.put("id", e.id); o.put("name", e.name); o.put("role", e.role);
                o.put("state", e.state); o.put("salary", e.salary); o.put("otRate", e.otRate);
                eArr.put(o);
            }
            JSONArray aArr = new JSONArray();
            for (AttLog a : attLogs) {
                JSONObject o = new JSONObject();
                o.put("empId", a.empId); o.put("empName", a.empName); o.put("date", a.date);
                o.put("status", a.status); o.put("inTime", a.inTime); o.put("outTime", a.outTime);
                o.put("isFriday", a.isFriday); o.put("workMins", a.workMins); o.put("otMins", a.otMins);
                aArr.put(o);
            }
            JSONArray vArr = new JSONArray();
            for (AdvLog v : advLogs) {
                JSONObject o = new JSONObject();
                o.put("empId", v.empId); o.put("empName", v.empName); o.put("date", v.date);
                o.put("amount", v.amount); o.put("reason", v.reason);
                o.put("fromWhom", v.fromWhom); o.put("method", v.method);
                vArr.put(o);
            }
            rootObj.put("employees", eArr);
            rootObj.put("attLogs", aArr);
            rootObj.put("advLogs", vArr);
            return rootObj.toString();
        } catch (Exception e) {
            return "{}";
        }
    }

    boolean importJsonString(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        try {
            JSONObject rootObj = new JSONObject(raw.trim());
            ArrayList<Employee> newEmp = new ArrayList<>();
            ArrayList<AttLog> newAtt = new ArrayList<>();
            ArrayList<AdvLog> newAdv = new ArrayList<>();

            JSONArray eArr = rootObj.optJSONArray("employees");
            if (eArr != null) {
                for (int i = 0; i < eArr.length(); i++) {
                    JSONObject o = eArr.getJSONObject(i);
                    newEmp.add(new Employee(
                        o.optString("id"), o.optString("name"), o.optString("role"),
                        o.optString("state", "Absent"), o.optInt("salary", 0), o.optInt("otRate", 80)
                    ));
                }
            }
            JSONArray aArr = rootObj.optJSONArray("attLogs");
            if (aArr != null) {
                for (int i = 0; i < aArr.length(); i++) {
                    JSONObject o = aArr.getJSONObject(i);
                    newAtt.add(new AttLog(
                        o.optString("empId"), o.optString("empName"), o.optString("date"),
                        o.optString("status"), o.optString("inTime"), o.optString("outTime"),
                        o.optBoolean("isFriday"), o.optInt("workMins"), o.optInt("otMins")
                    ));
                }
            }
            JSONArray vArr = rootObj.optJSONArray("advLogs");
            if (vArr != null) {
                for (int i = 0; i < vArr.length(); i++) {
                    JSONObject o = vArr.getJSONObject(i);
                    newAdv.add(new AdvLog(
                        o.optString("empId"), o.optString("empName"), o.optString("date"),
                        o.optInt("amount"), o.optString("reason"), o.optString("fromWhom"), o.optString("method")
                    ));
                }
            }
            employees = newEmp;
            attLogs = newAtt;
            advLogs = newAdv;
            saveData();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    void loadData() {
        String raw = getSharedPreferences("nuva_attendio_v2", MODE_PRIVATE).getString("data", null);
        if (raw == null) {
            loadDefaultData();
            return;
        }
        if (!importJsonString(raw)) {
            loadDefaultData();
        }
    }

    void saveData() {
        getSharedPreferences("nuva_attendio_v2", MODE_PRIVATE)
            .edit()
            .putString("data", exportJsonString())
            .apply();
    }

    void shareText(String subject, String body) {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_SUBJECT, subject);
        intent.putExtra(Intent.EXTRA_TEXT, body);
        startActivity(Intent.createChooser(intent, subject));
    }

    String buildSalaryCsv() {
        StringBuilder sb = new StringBuilder();
        sb.append("Name,Role,BaseSalary,OT_Hours,OT_Pay,Advance,NetPayable\n");
        for (Employee e : employees) {
            int otMins = getEmpOtMins(e.id);
            int otPay = (int) Math.round((otMins / 60.0) * e.otRate);
            int adv = getEmpAdv(e.id);
            int due = e.salary + otPay - adv;
            sb.append(e.name.replace(",", " ")).append(",")
              .append(e.role.replace(",", " ")).append(",")
              .append(e.salary).append(",")
              .append(String.format(Locale.US, "%.2f", otMins / 60.0)).append(",")
              .append(otPay).append(",")
              .append(adv).append(",")
              .append(due).append("\n");
        }
        return sb.toString();
    }

    TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(8, 8, 8, 8);
        return t;
    }

    Button button(String s, Runnable r) {
        Button b = new Button(this);
        b.setText(s);
        b.setOnClickListener(v -> r.run());
        return b;
    }

    LinearLayout card() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(20, 16, 20, 16);
        l.setBackgroundColor(Color.WHITE);
        return l;
    }

    void addGap(int h) {
        Space sp = new Space(this);
        sp.setMinimumHeight(h);
        root.addView(sp);
    }

    void start(String key, String title) {
        currentScreen = key;
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 24, 24, 24);
        root.setBackgroundColor(0xfff4f7fc);

        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(0xfff4f7fc);
        sc.setClipToPadding(false);
        sc.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(
                insets.getSystemWindowInsetLeft(),
                insets.getSystemWindowInsetTop(),
                insets.getSystemWindowInsetRight(),
                insets.getSystemWindowInsetBottom()
            );
            return insets.consumeSystemWindowInsets();
        });
        sc.addView(root);
        setContentView(sc);

        TextView h = label("NUVA ATTENDIO", 24, blue);
        h.setTypeface(null, 1);
        root.addView(h);
        root.addView(label(title, 16, Color.DKGRAY));
        addGap(10);
    }

    int getEmpOtMins(String empId) {
        int m = 0;
        for (AttLog a : attLogs) if (empId.equals(a.empId)) m += a.otMins;
        return m;
    }

    int getEmpAdv(String empId) {
        int sum = 0;
        for (AdvLog v : advLogs) if (empId.equals(v.empId)) sum += v.amount;
        return sum;
    }

    void home() {
        start("home", "Smart Attendance & Salary Management");
        int p = 0, a = 0, l = 0, hd = 0, totalSal = 0, totalOtPay = 0, totalAdv = 0;
        for (Employee e : employees) {
            if ("Present".equals(e.state)) p++;
            else if ("Absent".equals(e.state)) a++;
            else if ("Leave".equals(e.state)) l++;
            else if ("Half Day".equals(e.state)) hd++;
            totalSal += e.salary;
            totalOtPay += (int) Math.round((getEmpOtMins(e.id) / 60.0) * e.otRate);
            totalAdv += getEmpAdv(e.id);
        }

        LinearLayout box = card();
        box.addView(label("মোট কর্মচারী: " + employees.size() + "   |   উপস্থিত: " + p, 16, blue));
        box.addView(label("অনুপস্থিত: " + a + "   |   ছুটি: " + l + "   |   Half Day: " + hd, 15, dark));
        box.addView(label("মোট বেতন: ৳" + totalSal + "   |   ওভারটাইম: ৳" + totalOtPay, 15, green));
        box.addView(label("মোট অগ্রিম: ৳" + totalAdv + "   |   বাকি পাওনা: ৳" + (totalSal + totalOtPay - totalAdv), 16, blue));
        root.addView(box);
        addGap(14);

        root.addView(button("আজকের হাজিরা (Check-in / Out ও OT)", this::attendance));
        root.addView(button("অগ্রিম টাকার হিসাব (Advance History)", this::advanceScreen));
        root.addView(button("শুক্রবার (Friday) বিশেষ রিপোর্ট", this::fridayReport));
        root.addView(button("মাসিক বেতন রিপোর্ট", this::reports));
        root.addView(button("কর্মচারী পরিচালনা ও যোগ", this::employees));
        root.addView(button("সেটিংস, ব্যাকআপ ও অ্যাপ তথ্য", this::settings));
        root.addView(label("অফলাইন মোড চালু: সব হিসাব ফোনে নিরাপদে সংরক্ষিত হচ্ছে।", 13, Color.GRAY));
    }

    void attendance() {
        start("attendance", "Smart Attendance • ডিউটি ০৮:০০–১৭:০০ (৫টার পর OT)");
        for (Employee e : employees) {
            LinearLayout c = card();
            c.addView(label(e.name + " • " + e.state, 16, blue));
            c.addView(label("মোট ওভারটাইম: " + fmtHours(getEmpOtMins(e.id)), 14, green));
            c.addView(button("হাজিরা / Check-in & Out দিন", () -> openAttendanceDialog(e)));
            root.addView(c);
            addGap(10);
        }

        if (!attLogs.isEmpty()) {
            root.addView(label("সাম্প্রতিক হাজিরার রেকর্ড:", 16, dark));
            int startIdx = Math.max(0, attLogs.size() - 10);
            for (int i = attLogs.size() - 1; i >= startIdx; i--) {
                AttLog a = attLogs.get(i);
                String friTag = a.isFriday ? " [Friday]" : "";
                root.addView(label(a.date + friTag + " • " + a.empName + " (" + a.status + ")\nIn: " + a.inTime + " | Out: " + a.outTime + " | OT: " + fmtHours(a.otMins), 13, dark));
            }
        }
        root.addView(button("হোম", this::home));
    }

    void openAttendanceDialog(Employee e) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 16, 32, 8);

        Spinner sp = new Spinner(this);
        sp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, STATUS_OPTIONS));
        int idx = Arrays.asList(STATUS_OPTIONS).indexOf(e.state);
        if (idx >= 0) sp.setSelection(idx);

        EditText dateEt = new EditText(this);
        dateEt.setText(today());
        dateEt.setHint("তারিখ (YYYY-MM-DD)");

        CheckBox fridayCb = new CheckBox(this);
        fridayCb.setText("শুক্রবারের ডিউটি (Special Friday)");
        fridayCb.setChecked(isTodayFriday());

        final int[] inHM = {8, 0};
        final int[] outHM = {17, 0};

        Button inBtn = new Button(this);
        inBtn.setText("Check-in সময়: " + fmtTime(inHM[0], inHM[1]));
        inBtn.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            inHM[0] = h; inHM[1] = m;
            inBtn.setText("Check-in সময়: " + fmtTime(h, m));
        }, inHM[0], inHM[1], true).show());

        Button outBtn = new Button(this);
        outBtn.setText("Check-out সময়: " + fmtTime(outHM[0], outHM[1]));
        outBtn.setOnClickListener(v -> new TimePickerDialog(this, (tp, h, m) -> {
            outHM[0] = h; outHM[1] = m;
            outBtn.setText("Check-out সময়: " + fmtTime(h, m));
        }, outHM[0], outHM[1], true).show());

        box.addView(label("হাজিরার অবস্থা:", 14, Color.DKGRAY));
        box.addView(sp);
        box.addView(dateEt);
        box.addView(fridayCb);
        box.addView(inBtn);
        box.addView(outBtn);

        new AlertDialog.Builder(this)
            .setTitle(e.name + " - হাজিরা")
            .setView(box)
            .setPositiveButton("সংরক্ষণ", (d, w) -> {
                String st = STATUS_OPTIONS[sp.getSelectedItemPosition()];
                e.state = st;
                int inMin = inHM[0] * 60 + inHM[1];
                int outMin = outHM[0] * 60 + outHM[1];
                int work = 0, ot = 0;
                if (("Present".equals(st) || "Half Day".equals(st)) && outMin > inMin) {
                    work = outMin - inMin;
                    ot = Math.max(0, outMin - (17 * 60));
                }
                attLogs.add(new AttLog(
                    e.id, e.name, dateEt.getText().toString().trim(), st,
                    fmtTime(inHM[0], inHM[1]), fmtTime(outHM[0], outHM[1]),
                    fridayCb.isChecked(), work, ot
                ));
                saveData();
                Toast.makeText(this, "সংরক্ষিত! OT: " + fmtHours(ot), Toast.LENGTH_SHORT).show();
                attendance();
            })
            .setNegativeButton("বাতিল", null)
            .show();
    }

    void advanceScreen() {
        start("advance", "Advance Payment History");
        root.addView(button("+ নতুন অগ্রিম যোগ করুন", this::openAdvanceDialog));
        addGap(12);

        if (advLogs.isEmpty()) {
            root.addView(label("এখনো কোনো অগ্রিমের রেকর্ড নেই।", 15, Color.GRAY));
        } else {
            for (int i = advLogs.size() - 1; i >= 0; i--) {
                final int idx = i;
                AdvLog v = advLogs.get(i);
                LinearLayout c = card();
                c.addView(label(v.empName + " — ৳" + v.amount, 16, red));
                c.addView(label("তারিখ: " + v.date + " | মাধ্যম: " + v.method, 14, blue));
                c.addView(label("কারণ: " + v.reason + "\nদাতা: " + v.fromWhom, 14, dark));
                c.addView(button("রেকর্ড মুছুন", () -> {
                    advLogs.remove(idx);
                    saveData();
                    advanceScreen();
                }));
                root.addView(c);
                addGap(8);
            }
        }
        root.addView(button("হোম", this::home));
    }

    void openAdvanceDialog() {
        if (employees.isEmpty()) return;
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 16, 32, 8);

        String[] empNames = new String[employees.size()];
        for (int i = 0; i < employees.size(); i++) empNames[i] = employees.get(i).name;
        Spinner empSp = new Spinner(this);
        empSp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, empNames));

        EditText dateEt = new EditText(this);
        dateEt.setText(today());
        dateEt.setHint("তারিখ");

        EditText amtEt = new EditText(this);
        amtEt.setHint("টাকার পরিমাণ (৳)");
        amtEt.setInputType(InputType.TYPE_CLASS_NUMBER);

        EditText reasonEt = new EditText(this);
        reasonEt.setHint("কী কারণে টাকা নিয়েছেন");

        EditText fromEt = new EditText(this);
        fromEt.setHint("কার কাছ থেকে টাকা নিয়েছেন");

        Spinner methodSp = new Spinner(this);
        methodSp.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, PAYMENT_METHODS));

        EditText otherEt = new EditText(this);
        otherEt.setHint("অন্যান্য মাধ্যমের নাম লিখুন");
        otherEt.setVisibility(View.GONE);

        methodSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                otherEt.setVisibility(pos == 5 ? View.VISIBLE : View.GONE);
            }
            @Override
            public void onNothingSelected(AdapterView<?> p) {}
        });

        box.addView(label("কর্মচারী:", 13, Color.DKGRAY));
        box.addView(empSp);
        box.addView(dateEt);
        box.addView(amtEt);
        box.addView(reasonEt);
        box.addView(fromEt);
        box.addView(label("পেমেন্ট মাধ্যম:", 13, Color.DKGRAY));
        box.addView(methodSp);
        box.addView(otherEt);

        new AlertDialog.Builder(this)
            .setTitle("নতুন অগ্রিম")
            .setView(box)
            .setPositiveButton("সংরক্ষণ", (d, w) -> {
                try {
                    int amt = Integer.parseInt(amtEt.getText().toString().trim());
                    if (amt > 0) {
                        Employee emp = employees.get(empSp.getSelectedItemPosition());
                        int mPos = methodSp.getSelectedItemPosition();
                        String method = PAYMENT_METHODS[mPos];
                        if (mPos == 5 && !otherEt.getText().toString().trim().isEmpty()) {
                            method = otherEt.getText().toString().trim();
                        }
                        advLogs.add(new AdvLog(
                            emp.id, emp.name, dateEt.getText().toString().trim(), amt,
                            reasonEt.getText().toString().trim(), fromEt.getText().toString().trim(), method
                        ));
                        saveData();
                    }
                } catch (Exception ignored) {}
                advanceScreen();
            })
            .setNegativeButton("বাতিল", null)
            .show();
    }

    void fridayReport() {
        start("friday", "Special Friday Report");
        for (Employee e : employees) {
            int fCount = 0, fMins = 0;
            for (AttLog a : attLogs) {
                if (e.id.equals(a.empId) && a.isFriday && ("Present".equals(a.status) || "Half Day".equals(a.status))) {
                    fCount++;
                    fMins += a.workMins;
                }
            }
            LinearLayout c = card();
            c.addView(label(e.name, 16, blue));
            c.addView(label("মোট শুক্রবারের হাজিরা: " + fCount + " দিন\nমোট শুক্রবারের কাজের সময়: " + fmtHours(fMins), 14, dark));
            root.addView(c);
            addGap(8);
        }
        root.addView(button("হোম", this::home));
    }

    void reports() {
        start("reports", "Monthly Salary Report");
        root.addView(button("CSV রিপোর্ট শেয়ার / কপি করুন", () ->
            shareText("NUVA ATTENDIO Salary Report", buildSalaryCsv())
        ));
        addGap(10);

        for (Employee e : employees) {
            int otMins = getEmpOtMins(e.id);
            int otPay = (int) Math.round((otMins / 60.0) * e.otRate);
            int adv = getEmpAdv(e.id);
            int due = e.salary + otPay - adv;

            LinearLayout c = card();
            c.addView(label(e.name + " (" + e.role + ")", 16, blue));
            c.addView(label("মূল বেতন: ৳" + e.salary + "\nওভারটাইম (" + fmtHours(otMins) + " @ ৳" + e.otRate + "/ঘ.): +৳" + otPay + "\nমোট অগ্রিম: -৳" + adv, 14, dark));
            c.addView(label("সব হিসাব শেষে বাকি পাওনা: ৳" + due, 16, green));
            root.addView(c);
            addGap(10);
        }
        root.addView(button("হোম", this::home));
    }

    void employees() {
        start("employees", "কর্মচারী পরিচালনা");
        root.addView(button("+ নতুন কর্মচারী যোগ", this::addEmployeeDialog));
        addGap(10);

        for (Employee e : employees) {
            LinearLayout c = card();
            c.addView(label(e.name + " • " + e.role, 16, blue));
            c.addView(label("বেতন: ৳" + e.salary + " | OT রেট: ৳" + e.otRate + "/ঘ. | অগ্রিম: ৳" + getEmpAdv(e.id), 14, dark));
            c.addView(button("তথ্য ও বেতন সম্পাদনা", () -> editEmployeeDialog(e)));
            root.addView(c);
            addGap(10);
        }
        root.addView(button("হোম", this::home));
    }

    void addEmployeeDialog() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 16, 32, 8);

        EditText n = new EditText(this); n.setHint("কর্মচারীর নাম");
        EditText r = new EditText(this); r.setHint("পদবি");
        EditText s = new EditText(this); s.setHint("মাসিক বেতন (৳)"); s.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText ot = new EditText(this); ot.setHint("ওভারটাইম রেট প্রতি ঘণ্টা (৳)"); ot.setInputType(InputType.TYPE_CLASS_NUMBER); ot.setText("80");

        box.addView(n); box.addView(r); box.addView(s); box.addView(ot);

        new AlertDialog.Builder(this)
            .setTitle("নতুন কর্মচারী")
            .setView(box)
            .setPositiveButton("সংরক্ষণ", (d, w) -> {
                String name = n.getText().toString().trim();
                if (!name.isEmpty()) {
                    int sal = 0, rate = 80;
                    try { sal = Integer.parseInt(s.getText().toString().trim()); } catch (Exception ignored) {}
                    try { rate = Integer.parseInt(ot.getText().toString().trim()); } catch (Exception ignored) {}
                    employees.add(new Employee("e" + System.currentTimeMillis(), name, r.getText().toString().trim(), "Absent", sal, rate));
                    saveData();
                }
                employees();
            })
            .setNegativeButton("বাতিল", null)
            .show();
    }

    void editEmployeeDialog(Employee e) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 16, 32, 8);

        EditText n = new EditText(this); n.setText(e.name); n.setHint("নাম");
        EditText r = new EditText(this); r.setText(e.role); r.setHint("পদবি");
        EditText s = new EditText(this); s.setText(String.valueOf(e.salary)); s.setHint("মাসিক বেতন"); s.setInputType(InputType.TYPE_CLASS_NUMBER);
        EditText ot = new EditText(this); ot.setText(String.valueOf(e.otRate)); ot.setHint("OT রেট (৳/ঘণ্টা)"); ot.setInputType(InputType.TYPE_CLASS_NUMBER);

        box.addView(n); box.addView(r); box.addView(s); box.addView(ot);

        new AlertDialog.Builder(this)
            .setTitle("সম্পাদনা: " + e.name)
            .setView(box)
            .setPositiveButton("সংরক্ষণ", (d, w) -> {
                if (!n.getText().toString().trim().isEmpty()) e.name = n.getText().toString().trim();
                e.role = r.getText().toString().trim();
                try { e.salary = Integer.parseInt(s.getText().toString().trim()); } catch (Exception ignored) {}
                try { e.otRate = Integer.parseInt(ot.getText().toString().trim()); } catch (Exception ignored) {}
                saveData();
                employees();
            })
            .setNegativeButton("বন্ধ", null)
            .show();
    }

    void openRestoreDialog() {
        EditText input = new EditText(this);
        input.setHint("ব্যাকআপ করা JSON কোড এখানে পেস্ট করুন");
        new AlertDialog.Builder(this)
            .setTitle("ব্যাকআপ রিস্টোর করুন")
            .setView(input)
            .setPositiveButton("রিস্টোর", (d, w) -> {
                boolean ok = importJsonString(input.getText().toString());
                Toast.makeText(this, ok ? "ব্যাকআপ সফলভাবে রিস্টোর হয়েছে।" : "সঠিক JSON ব্যাকআপ পাওয়া যায়নি।", Toast.LENGTH_SHORT).show();
                if (ok) home();
            })
            .setNegativeButton("বাতিল", null)
            .show();
    }

    void settings() {
        start("settings", "সেটিংস, ব্যাকআপ ও অ্যাপ তথ্য");
        LinearLayout c = card();
        c.addView(label("ডিফল্ট ডিউটি সময়: সকাল ০৮:০০ – বিকেল ০৫:০০", 15, blue));
        c.addView(label("ওভারটাইম গণনা: বিকেল ০৫:০০-এর পর স্বয়ংক্রিয়", 15, dark));
        c.addView(label("ডাটা স্টোরেজ: অফলাইন লোকাল সেভ চালু", 15, green));
        c.addView(label("নোট: Google/Mobile Login ও Cloud Backup পরবর্তী অনলাইন ভার্সনে (Firebase) যুক্ত করা হবে।", 13, Color.GRAY));
        root.addView(c);
        addGap(12);

        root.addView(button("JSON ব্যাকআপ শেয়ার / কপি করুন", () ->
            shareText("NUVA ATTENDIO JSON Backup", exportJsonString())
        ));
        root.addView(button("JSON ব্যাকআপ রিস্টোর করুন", this::openRestoreDialog));
        root.addView(button("সব ডেটা রিসেট করুন (ডেমো ডেটায় ফিরুন)", () ->
            new AlertDialog.Builder(this)
                .setTitle("নিশ্চিত করুন")
                .setMessage("সব হাজিরা, অগ্রিম ও নতুন কর্মচারীর তথ্য মুছে ডেমো ডেটা ফিরিয়ে আনবেন?")
                .setPositiveButton("হ্যাঁ, রিসেট করুন", (d, w) -> { loadDefaultData(); home(); })
                .setNegativeButton("না", null)
                .show()
        ));
        root.addView(button("হোম", this::home));
    }
}

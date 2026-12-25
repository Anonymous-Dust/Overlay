package com.anonymousdust.ztehome;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

/** Framework-only home for Android KitKat, with D-pad focus and no services. */
public class MainActivity extends Activity {
    private int dp(int value) { return (int)(value * getResources().getDisplayMetrics().density); }
    @Override public void onCreate(Bundle state) { super.onCreate(state); }
    @Override public void onResume() { super.onResume(); render(); }
    private void render() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(32), dp(24), dp(32), dp(20));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xff172743, 0xff070b15}));
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm • EEEE, d MMMM");
        clock.setFormat12Hour("h:mm a • EEEE, d MMMM");
        clock.setTextSize(26); clock.setTextColor(Color.WHITE);
        root.addView(clock);
        TextView title = new TextView(this);
        title.setText("APLIKASI"); title.setTextColor(0xffc2cad8);
        title.setPadding(0, dp(24), 0, dp(12)); root.addView(title);
        ScrollView scroll = new ScrollView(this);
        LinearLayout rows = new LinearLayout(this); rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        List<ResolveInfo> apps = getPackageManager().queryIntentActivities(
                new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0);
        Collections.sort(apps, new ResolveInfo.DisplayNameComparator(getPackageManager()));
        Set<String> seen = new HashSet<String>();
        LinearLayout row = null; int count = 0;
        for (final ResolveInfo app : apps) {
            String pkg = app.activityInfo.packageName;
            if (pkg.equals(getPackageName()) || !seen.add(pkg)) continue;
            if (count++ % 5 == 0) { row = new LinearLayout(this); rows.addView(row); }
            final LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL); card.setGravity(Gravity.CENTER);
            card.setPadding(dp(8), dp(8), dp(8), dp(8));
            card.setFocusable(true); card.setClickable(true);
            card.setBackgroundColor(0xff243249);
            ImageView icon = new ImageView(this); icon.setImageDrawable(app.loadIcon(getPackageManager()));
            card.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));
            TextView label = new TextView(this); label.setText(app.loadLabel(getPackageManager()));
            label.setTextColor(Color.WHITE); label.setTextSize(12); label.setMaxLines(2); label.setGravity(Gravity.CENTER);
            card.addView(label);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(122), dp(100));
            params.setMargins(dp(4), dp(4), dp(4), dp(4)); row.addView(card, params);
            card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                public void onFocusChange(View v, boolean focus) { v.setBackgroundColor(focus ? 0xff466a9d : 0xff243249); }
            });
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    try { startActivity(new Intent(Intent.ACTION_MAIN).setClassName(app.activityInfo.packageName, app.activityInfo.name)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)); }
                    catch (RuntimeException e) { Toast.makeText(MainActivity.this, "Aplikasi tidak dapat dibuka", Toast.LENGTH_SHORT).show(); }
                }
            });
        }
        setContentView(root);
    }
    @Override public void onBackPressed() { }
}

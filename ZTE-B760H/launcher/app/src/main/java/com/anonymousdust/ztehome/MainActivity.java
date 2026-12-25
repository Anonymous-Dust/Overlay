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
        FrameLayout backdrop = new FrameLayout(this);
        ImageView wallpaper = new ImageView(this);
        wallpaper.setImageResource(R.drawable.wallpaper);
        wallpaper.setScaleType(ImageView.ScaleType.CENTER_CROP);
        backdrop.addView(wallpaper,new FrameLayout.LayoutParams(-1,-1));
        View shade = new View(this);
        shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0x88000000,0x22000000,0xee000000}));
        backdrop.addView(shade,new FrameLayout.LayoutParams(-1,-1));
        backdrop.addView(root,new FrameLayout.LayoutParams(-1,-1));
        TextClock clock = new TextClock(this);
        clock.setFormat24Hour("HH:mm\nEEEE, d MMMM");
        clock.setFormat12Hour("h:mm a\nEEEE, d MMMM");
        clock.setTextSize(30); clock.setTextColor(Color.WHITE);
        root.addView(clock);
        root.addView(new View(this),new LinearLayout.LayoutParams(1,0,1));
        final TextView title = new TextView(this);
        title.setText("Aplikasi"); title.setTextSize(32); title.setTextColor(Color.WHITE);
        title.setPadding(0, dp(24), 0, dp(12)); root.addView(title);
        ScrollView scroll = new ScrollView(this);
        LinearLayout rows = new LinearLayout(this); rows.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(rows); root.addView(scroll, new LinearLayout.LayoutParams(-1, dp(160)));
        TextView hint = new TextView(this);hint.setText("↓  SEMUA APLIKASI");hint.setTextColor(0xffdddddd);hint.setGravity(Gravity.CENTER);root.addView(hint);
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
            params.width=0;params.weight=1;params.height=dp(130);
            params.setMargins(dp(8), dp(8), dp(8), dp(8)); row.addView(card, params);
            card.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                public void onFocusChange(View v, boolean focus) {
                    GradientDrawable tile=new GradientDrawable();tile.setCornerRadius(dp(12));tile.setColor(focus?0xee466a9d:0xaa243249);v.setBackground(tile);
                    v.animate().scaleX(focus?1.04f:1).scaleY(focus?1.04f:1).setDuration(120).start();
                    if(focus)title.setText(app.loadLabel(getPackageManager()));
                }
            });
            card.setOnClickListener(new View.OnClickListener() {
                public void onClick(View v) {
                    try { startActivity(new Intent(Intent.ACTION_MAIN).setClassName(app.activityInfo.packageName, app.activityInfo.name)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)); }
                    catch (RuntimeException e) { Toast.makeText(MainActivity.this, "Aplikasi tidak dapat dibuka", Toast.LENGTH_SHORT).show(); }
                }
            });
        }
        setContentView(backdrop);
    }
    @Override public void onBackPressed() { }
}

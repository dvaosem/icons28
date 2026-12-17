package com.dvaosem.icons28;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.XmlResourceParser;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int BG = Color.parseColor("#1d1b19");
    private static final int FG = Color.parseColor("#e9e3d8");
    private static final int MUTED = Color.parseColor("#a39b8d");
    private static final int PANEL = Color.parseColor("#3f3a35");

    private String[] names;

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        names = getResources().getStringArray(R.array.icon_names);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(32), dp(16), dp(8));

        TextView title = new TextView(this);
        title.setText("icons28");
        title.setTextColor(FG);
        title.setTextSize(24);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText(names.length + " icons. Apply: Good Lock > Theme Park > Icon > Create new > Icon pack > icons28.");
        info.setTextColor(MUTED);
        info.setTextSize(14);
        info.setPadding(0, dp(6), 0, dp(10));
        root.addView(info);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        Button update = new Button(this);
        update.setText("Get latest version");
        update.setAllCaps(false);
        update.setTextColor(FG);
        update.setBackgroundColor(PANEL);
        update.setOnClickListener(v -> startActivity(new Intent(Intent.ACTION_VIEW,
                Uri.parse("https://github.com/dvaosem/icons28/releases/latest"))));
        row.addView(update);
        Button missing = new Button(this);
        missing.setText("Share missing apps");
        missing.setAllCaps(false);
        missing.setTextColor(FG);
        missing.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = dp(8);
        missing.setLayoutParams(lp);
        missing.setOnClickListener(v -> shareMissing());
        row.addView(missing);
        root.addView(row);

        GridView grid = new GridView(this);
        grid.setNumColumns(GridView.AUTO_FIT);
        grid.setColumnWidth(dp(72));
        grid.setStretchMode(GridView.STRETCH_COLUMN_WIDTH);
        grid.setVerticalSpacing(dp(12));
        grid.setPadding(0, dp(12), 0, dp(12));
        grid.setAdapter(new Adapter());
        root.addView(grid, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView foot = new TextView(this);
        foot.setText(android.text.Html.fromHtml("by <a href=\"https://dvaosem.com\">dvaosem</a>", android.text.Html.FROM_HTML_MODE_LEGACY));
        foot.setMovementMethod(LinkMovementMethod.getInstance());
        foot.setLinkTextColor(MUTED);
        foot.setTextColor(MUTED);
        foot.setGravity(Gravity.CENTER);
        foot.setPadding(0, dp(4), 0, dp(8));
        root.addView(foot);

        setContentView(root);
    }

    /** Lists installed launcher apps that this pack has no icon for, as "label | package/activity". */
    private void shareMissing() {
        try {
            Set<String> themed = new HashSet<>();
            XmlResourceParser xp = getResources().getXml(R.xml.appfilter);
            while (xp.getEventType() != XmlResourceParser.END_DOCUMENT) {
                if (xp.getEventType() == XmlResourceParser.START_TAG && "item".equals(xp.getName())) {
                    String c = xp.getAttributeValue(null, "component");
                    if (c != null && c.startsWith("ComponentInfo{") && c.endsWith("}")) {
                        themed.add(c.substring(14, c.length() - 1));
                    }
                }
                xp.next();
            }
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            PackageManager pm = getPackageManager();
            List<String> lines = new ArrayList<>();
            int total = 0;
            for (ResolveInfo ri : pm.queryIntentActivities(q, 0)) {
                total++;
                String comp = ri.activityInfo.packageName + "/" + ri.activityInfo.name;
                if (!themed.contains(comp)) {
                    lines.add(ri.loadLabel(pm) + " | " + comp);
                }
            }
            Collections.sort(lines, String.CASE_INSENSITIVE_ORDER);
            StringBuilder sb = new StringBuilder("icons28 missing apps (" + lines.size() + " of " + total + ")\n");
            for (String l : lines) sb.append(l).append('\n');
            String text = sb.toString();
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("icons28", text));
            Toast.makeText(this, lines.size() + " apps copied to clipboard", Toast.LENGTH_LONG).show();
            Intent send = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(send, "Share missing apps"));
        } catch (Exception e) {
            Toast.makeText(this, "Failed: " + e, Toast.LENGTH_LONG).show();
        }
    }

    private class Adapter extends BaseAdapter {
        @Override public int getCount() { return names.length; }
        @Override public Object getItem(int i) { return names[i]; }
        @Override public long getItemId(int i) { return i; }
        @Override public View getView(int i, View v, ViewGroup p) {
            ImageView iv = v instanceof ImageView ? (ImageView) v : new ImageView(MainActivity.this);
            int id = getResources().getIdentifier(names[i], "drawable", getPackageName());
            iv.setImageResource(id);
            iv.setLayoutParams(new GridView.LayoutParams(dp(60), dp(60)));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            return iv;
        }
    }
}

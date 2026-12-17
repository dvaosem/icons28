package com.dvaosem.icons28;

import android.app.Activity;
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

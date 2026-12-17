package com.dvaosem.icons28;

import android.app.Activity;
import android.app.DownloadManager;
import android.content.BroadcastReceiver;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Environment;
import android.provider.Settings;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;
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
    private Button update;
    private String pendingUrl;
    private long downloadId = -1;
    private int currentBuild = 0;

    private int dp(int v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        names = getResources().getStringArray(R.array.icon_names);
        try { currentBuild = getPackageManager().getPackageInfo(getPackageName(), 0).versionCode; } catch (Exception ignored) { }
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(16), dp(32), dp(16), dp(8));

        TextView title = new TextView(this);
        title.setText(getString(R.string.app_name) + "  \u00b7  build " + currentBuild);
        title.setTextColor(FG);
        title.setTextSize(24);
        root.addView(title);

        TextView info = new TextView(this);
        info.setText(names.length + " icons. Apply: Good Lock > Theme Park > Icon > Create new > Icon pack > " + getString(R.string.app_name) + ".");
        info.setTextColor(MUTED);
        info.setTextSize(14);
        info.setPadding(0, dp(6), 0, dp(10));
        root.addView(info);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        update = new Button(this);
        update.setText("Check for update");
        update.setAllCaps(false);
        update.setTextColor(FG);
        update.setBackgroundColor(PANEL);
        update.setOnClickListener(v -> {
            if (pendingUrl != null) startDownload(pendingUrl); else checkUpdate(true);
        });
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
        checkUpdate(false);
    }

    /** Asks GitHub for the latest release; tag is "build-N" and N equals the versionCode of that build. */
    private void checkUpdate(final boolean manual) {
        if (manual) update.setText("Checking...");
        new Thread(() -> {
            String url = null;
            int latest = 0;
            String error = null;
            try {
                HttpURLConnection c = (HttpURLConnection) new URL("https://api.github.com/repos/dvaosem/icons28/releases/latest").openConnection();
                c.setRequestProperty("Accept", "application/vnd.github+json");
                c.setRequestProperty("User-Agent", "icons28");
                c.setConnectTimeout(10000);
                c.setReadTimeout(15000);
                if (c.getResponseCode() != 200) throw new Exception("HTTP " + c.getResponseCode());
                BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = r.readLine()) != null) sb.append(line);
                r.close();
                JSONObject j = new JSONObject(sb.toString());
                latest = Integer.parseInt(j.getString("tag_name").replaceAll("[^0-9]", ""));
                JSONArray assets = j.getJSONArray("assets");
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject a = assets.getJSONObject(i);
                    if (getString(R.string.update_asset).equals(a.getString("name"))) url = a.getString("browser_download_url");
                }
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String fUrl = url;
            final int fLatest = latest;
            final String fError = error;
            runOnUiThread(() -> {
                if (fError != null || fUrl == null) {
                    update.setText("Check for update");
                    if (manual) Toast.makeText(this, "Update check failed: " + (fError != null ? fError : "no APK in release"), Toast.LENGTH_LONG).show();
                } else if (fLatest > currentBuild) {
                    pendingUrl = fUrl;
                    update.setText("Install build " + fLatest);
                } else {
                    update.setText("Up to date");
                    if (manual) Toast.makeText(this, "Already on the latest build (" + currentBuild + ")", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void startDownload(String url) {
        if (Build.VERSION.SDK_INT >= 26 && !getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(this, "Allow installs from this app, then tap again", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName())));
            return;
        }
        File old = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "icons28-update.apk");
        if (old.exists()) old.delete();
        DownloadManager dm = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
        DownloadManager.Request rq = new DownloadManager.Request(Uri.parse(url));
        rq.setTitle("icons28 update");
        rq.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        rq.setDestinationInExternalFilesDir(this, Environment.DIRECTORY_DOWNLOADS, "icons28-update.apk");
        downloadId = dm.enqueue(rq);
        update.setText("Downloading...");
        BroadcastReceiver done = new BroadcastReceiver() {
            @Override public void onReceive(Context ctx, Intent i) {
                if (i.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1) != downloadId) return;
                try { unregisterReceiver(this); } catch (Exception ignored) { }
                Uri apk = dm.getUriForDownloadedFile(downloadId);
                if (apk == null) {
                    update.setText("Download failed, tap to retry");
                    return;
                }
                update.setText("Installing...");
                startActivity(new Intent(Intent.ACTION_VIEW)
                        .setDataAndType(apk, "application/vnd.android.package-archive")
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK));
            }
        };
        IntentFilter f = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(done, f, Context.RECEIVER_EXPORTED);
        else registerReceiver(done, f);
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

package os.liqua.launcher;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.webkit.*;
import java.io.ByteArrayOutputStream;
import java.util.*;
import org.json.*;

public class Main extends Activity {
    private WebView web;
    private final BroadcastReceiver packages = new BroadcastReceiver() {
        public void onReceive(Context c, Intent i) { js("load()"); }
    };

    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0);
        getWindow().setNavigationBarColor(0);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.loadUrl("file:///android_asset/index.html");
        setContentView(web);
        IntentFilter f = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        f.addAction(Intent.ACTION_PACKAGE_REMOVED);
        f.addDataScheme("package");
        registerReceiver(packages, f);
    }

    protected void onDestroy() { unregisterReceiver(packages); super.onDestroy(); }
    protected void onResume() { super.onResume(); js("back()"); }
    protected void onNewIntent(Intent i) { super.onNewIntent(i); js("back()"); }
    public void onBackPressed() { js("back()"); }
    private void js(String code) { web.evaluateJavascript(code, null); }

    class Bridge {
        @JavascriptInterface public String apps() {
            PackageManager pm = getPackageManager();
            Intent q = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
            List<ResolveInfo> list = pm.queryIntentActivities(q, 0);
            Collections.sort(list, new ResolveInfo.DisplayNameComparator(pm));
            JSONArray out = new JSONArray();
            for (ResolveInfo r : list) {
                if (r.activityInfo.packageName.equals(getPackageName())) continue;
                try {
                    Drawable d = r.loadIcon(pm);
                    Bitmap bm = Bitmap.createBitmap(144, 144, Bitmap.Config.ARGB_8888);
                    d.setBounds(0, 0, 144, 144);
                    d.draw(new Canvas(bm));
                    ByteArrayOutputStream s = new ByteArrayOutputStream();
                    bm.compress(Bitmap.CompressFormat.PNG, 100, s);
                    out.put(new JSONObject().put("n", r.loadLabel(pm).toString())
                        .put("p", r.activityInfo.packageName).put("c", r.activityInfo.name)
                        .put("i", Base64.encodeToString(s.toByteArray(), Base64.NO_WRAP)));
                } catch (Exception ignored) { }
            }
            return out.toString();
        }

        @JavascriptInterface public void launch(String p, String c, int x, int y, int w, int h) {
            runOnUiThread(() -> {
                Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
                    .setClassName(p, c)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                float k = getResources().getDisplayMetrics().density;
                try {
                    startActivity(i, ActivityOptions.makeScaleUpAnimation(web,
                        (int) (x * k), (int) (y * k), (int) (w * k), (int) (h * k)).toBundle());
                } catch (Exception ignored) { }
            });
        }

        @JavascriptInterface public void home() {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
        }
    }
}

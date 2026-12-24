package se.rob.betlehem;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import java.io.File;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.FrameLayout;

public class Main extends Activity {
  static final String BASE = "https://raw.githubusercontent.com/cruzin4bruzinrl-code/betlehem/main/ut/";
  static final int BUILT = 4; // spelversionen som ligger i APK:n
  WebView web; String css = ""; Updater up; int shown; long last; boolean busy, asked;
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    final FrameLayout root = new FrameLayout(this);
    web = new WebView(this);
    web.setBackgroundColor(0xFF0B1020);
    web.setOverScrollMode(View.OVER_SCROLL_NEVER);
    WebSettings s = web.getSettings();
    s.setAllowFileAccess(true); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false); s.setTextZoom(100);
    web.addJavascriptInterface(new Bridge(), "AndroidApp");
    web.setWebViewClient(new WebViewClient() {
      @Override public void onPageFinished(WebView v, String u) { v.evaluateJavascript(css, null); }
      @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) { return true; }
      @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) { recreate(); return true; }
    });
    root.addView(web, new FrameLayout.LayoutParams(-1, -1));
    setContentView(root);
    root.setOnApplyWindowInsetsListener((v, in) -> {
      int kb = 0;
      if (Build.VERSION.SDK_INT >= 30) { Insets i = in.getInsets(WindowInsets.Type.ime()); kb = i.bottom; }
      root.setPadding(0, 0, 0, kb);
      DisplayCutout c = in.getDisplayCutout(); float d = getResources().getDisplayMetrics().density;
      css = c == null ? set(0, 0, 0) : set(c.getSafeInsetTop() / d, c.getSafeInsetLeft() / d, c.getSafeInsetRight() / d);
      web.evaluateJavascript(css, null);
      return Build.VERSION.SDK_INT >= 30 ? WindowInsets.CONSUMED : in.consumeSystemWindowInsets();
    });
    if (Build.VERSION.SDK_INT >= 33)
      getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, this::back);
    hide();
    up = new Updater(BASE, new File(getFilesDir(), "spel"));
    if (up.stored() <= BUILT) up.prune(0);
    load();
  }
  /** Visa nyaste spelet. Startar en hämtad version inte som den ska används den inbyggda i stället. */
  void load() {
    int v = up.stored();
    if (v > BUILT) {
      shown = v; web.loadUrl(Uri.fromFile(up.file(v)).toString());
      web.postDelayed(() -> { if (shown == v && !isDestroyed()) web.evaluateJavascript("!!(window.Game&&window.atHome&&document.querySelector('#panel button'))", ok -> {
        if ("true".equals(ok)) { up.cleanBelow(v); return; }
        getPreferences(0).edit().putInt("bad", v).apply(); up.prune(0); load();
      }); }, 9000);
    } else { shown = BUILT; web.loadUrl("file:///android_asset/index.html"); }
  }
  void check() {
    if (busy || System.currentTimeMillis() - last < 60000) return;
    busy = true; last = System.currentTimeMillis();
    int bad = getPreferences(0).getInt("bad", 0), have = Math.max(BUILT, up.stored());
    new Thread(() -> {
      try { up.check(have, bad); } catch (Exception e) { /* inget nät: spelet fungerar ändå */ }
      runOnUiThread(() -> { busy = false; if (!isDestroyed()) apply(); });
    }).start();
  }
  /** Byt bara på startsidan, aldrig mitt i ett spel. */
  void apply() {
    web.evaluateJavascript("!!(window.atHome&&atHome())", h -> {
      if (!"true".equals(h) || isFinishing()) return;
      if (up.stored() > shown) load();
      if (!asked && up.apk != null && up.app > code()) {
        asked = true;
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert).setTitle("Ny version av appen").setMessage("Hämta och installera den ovanpå den gamla. Namn och priser finns kvar.")
          .setPositiveButton("Hämta", (d, w) -> { try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(BASE + up.apk))); } catch (Exception e) { } })
          .setNegativeButton("Senare", null).show();
      }
    });
  }
  int code() { try { return (int) getPackageManager().getPackageInfo(getPackageName(), 0).getLongVersionCode(); } catch (Exception e) { return Integer.MAX_VALUE; } }
  static String set(float t, float l, float r) {
    return "(function(s){s.setProperty('--ct','" + t + "px');s.setProperty('--cl','" + l + "px');s.setProperty('--cr','" + r + "px')})(document.documentElement.style)";
  }
  void back() { web.evaluateJavascript("window.goBack?goBack():false", r -> { if (!"true".equals(r)) moveTaskToBack(true); }); }
  @Override public void onBackPressed() { back(); }
  @SuppressWarnings("deprecation") void hide() {
    if (Build.VERSION.SDK_INT >= 30) {
      getWindow().setDecorFitsSystemWindows(false);
      WindowInsetsController c = getWindow().getDecorView().getWindowInsetsController();
      if (c != null) { c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE); c.hide(WindowInsets.Type.systemBars()); }
    } else getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
  }
  @Override public void onWindowFocusChanged(boolean f) { super.onWindowFocusChanged(f); if (f) hide(); }
  @Override protected void onPause() { super.onPause(); web.onPause(); web.pauseTimers(); }
  @Override protected void onResume() { super.onResume(); web.resumeTimers(); web.onResume(); check(); }
  @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }
  class Bridge {
    @JavascriptInterface public void turn() {
      runOnUiThread(() -> setRequestedOrientation(getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE
        ? ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT : ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE));
    }
  }
}

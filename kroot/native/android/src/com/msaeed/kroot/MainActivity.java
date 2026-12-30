package com.msaeed.kroot;
import android.app.Activity;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.content.pm.PackageManager;
import android.util.Base64;
import java.io.*;
import java.util.*;
import android.webkit.*;
import android.widget.Toast;
public class MainActivity extends Activity {
  // البرنامج بيتفتح من الرابط ده، فالتحديثات بتوصل لوحدها. ومن غير نت بيفتح آخر نسخة محفوظة
  static final String APP = "https://sm0902556-sketch.github.io/kashf-omal/kroot/";
  WebView w;
  static byte[] read(InputStream i) throws IOException {
    try { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[16384]; int n; while ((n = i.read(b)) > 0) o.write(b, 0, n); return o.toByteArray(); } finally { i.close(); }
  }
  static boolean whole(byte[] d) throws IOException { String s = new String(d, "UTF-8"); return s.contains("kroot-calc-v1") && s.trim().endsWith("</html>"); }
  static int num(byte[] d) throws IOException { // رقم الإصدار للمقارنة: 1.10 أحدث من 1.9
    java.util.regex.Matcher m = java.util.regex.Pattern.compile("VER='(\\d+)\\.(\\d+)'").matcher(new String(d, "UTF-8"));
    return m.find() ? Integer.parseInt(m.group(1)) * 10000 + Integer.parseInt(m.group(2)) : 0;
  }
  byte[] page() throws IOException {
    File f = new File(getFilesDir(), "page.html");
    try {
      java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(APP + "index.html?t=" + System.currentTimeMillis()).openConnection();
      c.setConnectTimeout(5000); c.setReadTimeout(7000); c.setUseCaches(false); c.setInstanceFollowRedirects(false);
      try {
        if (c.getResponseCode() == 200) {
          byte[] d = read(c.getInputStream());
          if (whole(d)) {
            File t = new File(getFilesDir(), "page.tmp"); FileOutputStream o = new FileOutputStream(t);
            try { o.write(d); } finally { o.close(); }
            t.renameTo(f); return d;
          }
        }
      } finally { c.disconnect(); }
    } catch (IOException e) { }
    byte[] a = read(getAssets().open("index.html"));
    if (f.exists()) { byte[] d = read(new FileInputStream(f)); if (whole(d) && num(d) >= num(a)) return d; }
    return a;
  }
  void say(final String t) {
    runOnUiThread(new Runnable(){ public void run(){ w.evaluateJavascript("krootSay(" + org.json.JSONObject.quote(t) + ")", null); }});
  }
  boolean has(String p) {
    try { getPackageManager().getPackageInfo(p, 0); return true; } catch (PackageManager.NameNotFoundException e) { return false; }
  }
  Intent bill(Uri u, String pkg) {
    Intent i = new Intent(Intent.ACTION_SEND).setType("application/pdf").putExtra(Intent.EXTRA_STREAM, u);
    i.setClipData(ClipData.newRawUri("", u));
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
    if (pkg != null) i.setPackage(pkg);
    return i;
  }
  Uri cache(String b64, String name) throws IOException {
    File d = new File(getCacheDir(), "bills"); d.mkdirs();
    File[] old = d.listFiles();
    if (old != null) for (File f : old) if (System.currentTimeMillis() - f.lastModified() > 86400000L) f.delete();
    FileOutputStream o = new FileOutputStream(new File(d, new File(name).getName()));
    try { o.write(Base64.decode(b64, Base64.DEFAULT)); } finally { o.close(); }
    return new Uri.Builder().scheme("content").authority("com.msaeed.kroot.bills").appendPath(new File(name).getName()).build();
  }
  // واتساب العادي والبيزنس: لو الاتنين موجودين يسألك، ولو مفيش يفتح كل برامج المشاركة
  void share(Uri u, boolean wa) {
    boolean a = wa && has("com.whatsapp"), b = wa && has("com.whatsapp.w4b");
    Intent i;
    if (a && b) i = Intent.createChooser(bill(u, "com.whatsapp"), "ابعت الفاتورة").putExtra(Intent.EXTRA_INITIAL_INTENTS, new Parcelable[]{ bill(u, "com.whatsapp.w4b") });
    else if (a || b) i = bill(u, a ? "com.whatsapp" : "com.whatsapp.w4b");
    else i = Intent.createChooser(bill(u, null), "ابعت الفاتورة");
    try { startActivity(i); } catch (ActivityNotFoundException e) { startActivity(Intent.createChooser(bill(u, null), "ابعت الفاتورة")); }
  }
  @Override protected void onPause() { super.onPause(); w.onPause(); }
  @Override protected void onResume() { super.onResume(); w.onResume(); }
  class Bridge {
    @JavascriptInterface public int code() { return 4; }
    @JavascriptInterface public synchronized void put(String j) {
      try {
        File t = new File(getFilesDir(), "data.tmp"); FileOutputStream o = new FileOutputStream(t);
        try { o.write(j.getBytes("UTF-8")); o.getFD().sync(); } finally { o.close(); }
        t.renameTo(new File(getFilesDir(), "data.json"));
      } catch (IOException e) { say("الحفظ على الموبايل ما اكتملش: " + e.getMessage()); }
    }
    @JavascriptInterface public synchronized String get() {
      try { return new String(read(new FileInputStream(new File(getFilesDir(), "data.json"))), "UTF-8"); } catch (IOException e) { return "null"; }
    }
    @JavascriptInterface public void sharePdf(String b64, String name) {
      try {
        final Uri u = cache(b64, name);
        runOnUiThread(new Runnable(){ public void run(){ share(u, true); }});
      } catch (Exception e) { say("الفاتورة ما اتعملتش: " + e.getMessage()); }
    }
    @JavascriptInterface public void savePdf(String b64, String name) {
      try {
        if (Build.VERSION.SDK_INT < 29) { // أندرويد قديم: اختار مكان الحفظ من قايمة المشاركة
          final Uri u = cache(b64, name);
          runOnUiThread(new Runnable(){ public void run(){ share(u, false); }});
          return;
        }
        ContentValues v = new ContentValues();
        v.put("_display_name", name); v.put("mime_type", "application/pdf"); v.put("relative_path", "Download/فواتير كروت النت");
        Uri u = getContentResolver().insert(Uri.parse("content://media/external/downloads"), v);
        OutputStream o = getContentResolver().openOutputStream(u);
        try { o.write(Base64.decode(b64, Base64.DEFAULT)); } finally { o.close(); }
        say("الفاتورة اتحفظت في التنزيلات، فولدر فواتير كروت النت");
      } catch (Exception e) { say("الفاتورة ما اتحفظتش: " + e.getMessage()); }
    }
    @JavascriptInterface public void copy(final String t) {
      runOnUiThread(new Runnable(){ public void run(){
        ((ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("kroot", t)); }});
    }
  }
  @Override protected void onCreate(Bundle b) {
    super.onCreate(b);
    w = new WebView(this);
    w.setBackgroundColor(getResources().getColor(R.color.bg));
    WebSettings s = w.getSettings();
    s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true); s.setTextZoom(100);
    w.addJavascriptInterface(new Bridge(), "Kroot");
    w.setWebViewClient(new WebViewClient(){
      @Override public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
        String u = r.getUrl().toString(); int q = u.indexOf('?'); if (q > 0) u = u.substring(0, q);
        if (!"GET".equals(r.getMethod()) || !(u.equals(APP) || u.equals(APP + "index.html"))) return null;
        try { return new WebResourceResponse("text/html", "utf-8", new ByteArrayInputStream(page())); } catch (IOException e) { return null; }
      }
      @Override public boolean shouldOverrideUrlLoading(WebView v, String u) {
        if (u.startsWith(APP)) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(u))); }
        catch (ActivityNotFoundException e) { Toast.makeText(MainActivity.this, "مفيش برنامج يفتح الرابط", Toast.LENGTH_SHORT).show(); }
        return true;
      }
    });
    setContentView(w);
    w.loadUrl(APP);
  }
  @Override protected void onDestroy() { w.destroy(); super.onDestroy(); }
}

package com.msaeed.kashf;

// كشف العمال — المبرمج محمد سعيد 01123840671
// التطبيق بيفتح البرنامج من الرابط، فأي تحديث بيوصل لوحده من غير تثبيت.

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends Activity {
    static final String APP_URL = "https://sm0902556-sketch.github.io/kashf-omal/";
    static final String HOST = "sm0902556-sketch.github.io";
    static final int FILE_REQ = 7;
    WebView web;
    ValueCallback<Uri[]> fileCb;
    File photo;
    SharedPreferences prefs;
    boolean unlocked = false, prompting = false;
    long leftAt = 0;
    static final long RELOCK_MS = 60_000;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(Color.parseColor("#173F78"));
        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#E9EEF4"));
        setContentView(web);
        prefs = getSharedPreferences("kashf", MODE_PRIVATE);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setTextZoom(100);
        s.setAllowFileAccess(false);
        web.addJavascriptInterface(new Bridge(), "Android");
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if ("https".equals(u.getScheme()) && HOST.equals(u.getHost())) return false;
                openExternal(u);
                return true;
            }
            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (!r.isForMainFrame()) return;
                String h = "<html dir=rtl><meta name=viewport content='width=device-width'><body style='font-family:sans-serif;text-align:center;padding:80px 24px;background:#E9EEF4;color:#12243B'><h2>محتاج نت أول مرة بس</h2><p>افتح النت وجرب تاني، وبعد كده البرنامج هيشتغل من غير نت.</p><p><a style='display:inline-block;background:#1D4E92;color:#fff;padding:14px 30px;border-radius:14px;text-decoration:none' href='" + APP_URL + "'>جرب تاني</a></p></body></html>";
                v.loadDataWithBaseURL(null, h, "text/html", "utf-8", null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (fileCb != null) fileCb.onReceiveValue(null);
                fileCb = cb;
                photo = null;
                try {
                    boolean img = p.getAcceptTypes().length > 0 && p.getAcceptTypes()[0].startsWith("image");
                    Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
                    pick.addCategory(Intent.CATEGORY_OPENABLE);
                    pick.setType(img ? "image/*" : "*/*");
                    Intent ch = Intent.createChooser(pick, img ? "صورة البطاقة" : "اختار الملف");
                    if (img) {
                        photo = new File(shareDir(), "camera.jpg");
                        new FileOutputStream(photo).close();
                        Intent cam = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
                        cam.putExtra(MediaStore.EXTRA_OUTPUT, uriOf(photo));
                        cam.setClipData(android.content.ClipData.newRawUri("", uriOf(photo)));
                        cam.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        ch.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{cam});
                    }
                    startActivityForResult(ch, FILE_REQ);
                } catch (Exception e) {
                    fileCb = null;
                    toast("ماعرفتش أفتح الصور");
                    return false;
                }
                return true;
            }
        });
        if (b == null || web.restoreState(b) == null) web.loadUrl(APP_URL);
        if (bioLockOn()) { web.setVisibility(View.INVISIBLE); unlock(); } else unlocked = true;
    }

    File shareDir() { File d = new File(getCacheDir(), "share"); d.mkdirs(); return d; }
    Uri uriOf(File f) { return Uri.parse("content://" + getPackageName() + ".files/share/" + Uri.encode(f.getName())); }
    void toast(String m) { runOnUiThread(() -> Toast.makeText(this, m, Toast.LENGTH_LONG).show()); }

    void openExternal(Uri u) {
        String sc = u.getScheme();
        if (!"https".equals(sc) && !"http".equals(sc) && !"tel".equals(sc) && !"whatsapp".equals(sc)) return;
        try { startActivity(new Intent("tel".equals(sc) ? Intent.ACTION_DIAL : Intent.ACTION_VIEW, u)); }
        catch (Exception e) { toast("مفيش تطبيق يفتح الرابط ده"); }
    }

    File writeCache(String b64, String name) throws Exception {
        File f = new File(shareDir(), name.replaceAll("[\\\\/:*?\"<>|]", "_"));
        try (FileOutputStream o = new FileOutputStream(f)) { o.write(Base64.decode(b64, Base64.DEFAULT)); }
        return f;
    }

    Intent shareIntent(File f, String mime) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType(mime);
        i.putExtra(Intent.EXTRA_STREAM, uriOf(f));
        i.setClipData(android.content.ClipData.newRawUri("", uriOf(f)));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return i;
    }

    class Bridge {
        // إرسال PDF على واتساب: لو فيه رقم بيفتح محادثته على طول
        @JavascriptInterface
        public void sharePdf(String b64, String name, String phone, String text) {
            try {
                Intent i = shareIntent(writeCache(b64, name), "application/pdf");
                if (text != null && !text.isEmpty()) i.putExtra(Intent.EXTRA_TEXT, text);
                String ph = phone == null ? "" : phone.replaceAll("\\D", "");
                if (ph.startsWith("0")) ph = "2" + ph;
                for (String pkg : new String[]{"com.whatsapp", "com.whatsapp.w4b"}) {
                    if (ph.isEmpty()) break;
                    try {
                        Intent wi = new Intent(i);
                        wi.setPackage(pkg);
                        wi.putExtra("jid", ph + "@s.whatsapp.net");
                        startActivity(wi);
                        return;
                    } catch (ActivityNotFoundException ignored) { }
                }
                startActivity(Intent.createChooser(i, "إرسال الكشف"));
            } catch (Exception e) { toast("حصلت مشكلة في إرسال الملف"); }
        }

        @JavascriptInterface
        public void shareFile(String b64, String name, String mime) {
            try { startActivity(Intent.createChooser(shareIntent(writeCache(b64, name), mime), "إرسال الملف")); }
            catch (Exception e) { toast("حصلت مشكلة في إرسال الملف"); }
        }

        @JavascriptInterface
        public void saveFile(String b64, String name, String mime) {
            if (Build.VERSION.SDK_INT < 29) { shareFile(b64, name, mime); return; }
            try {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/كشف العمال");
                Uri u = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                try (OutputStream o = getContentResolver().openOutputStream(u)) { o.write(Base64.decode(b64, Base64.DEFAULT)); }
                toast("اتحفظ في التنزيلات، فولدر كشف العمال");
            } catch (Exception e) { toast("حصلت مشكلة في حفظ الملف"); }
        }

        @JavascriptInterface
        public boolean hasBiometric() { return bioSupported(); }

        @JavascriptInterface
        public boolean getBioLock() { return bioLockOn(); }

        // تشغيل أو إيقاف القفل: لازم البصمة الأول
        @JavascriptInterface
        public void setBioLock(boolean on) {
            runOnUiThread(() -> authenticate(on ? "أكد البصمة لتشغيل القفل" : "أكد البصمة لإيقاف القفل", ok -> {
                if (ok) prefs.edit().putBoolean("bioLock", on).apply();
                web.evaluateJavascript("window.bioLockChanged&&bioLockChanged(" + bioLockOn() + "," + ok + ")", null);
            }));
        }

        @JavascriptInterface
        public int apkCode() {
            try {
                PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
                return pi.versionCode;
            } catch (Exception e) { return 0; }
        }
    }

    // ===================== قفل البصمة =====================
    static final int AUTH = Build.VERSION.SDK_INT >= 30 ? (BiometricManager.Authenticators.BIOMETRIC_WEAK | BiometricManager.Authenticators.DEVICE_CREDENTIAL) : 0;

    boolean bioSupported() {
        if (Build.VERSION.SDK_INT < 28) return false;
        if (Build.VERSION.SDK_INT >= 30) {
            BiometricManager m = getSystemService(BiometricManager.class);
            return m != null && m.canAuthenticate(AUTH) == BiometricManager.BIOMETRIC_SUCCESS;
        }
        if (Build.VERSION.SDK_INT == 29) {
            BiometricManager m = getSystemService(BiometricManager.class);
            return m != null && m.canAuthenticate() == BiometricManager.BIOMETRIC_SUCCESS;
        }
        return getPackageManager().hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
                && ((android.app.KeyguardManager) getSystemService(KEYGUARD_SERVICE)).isDeviceSecure();
    }

    // القفل مفعّل من الأول على أي موبايل عليه بصمة أو قفل شاشة
    boolean bioLockOn() { return prefs.getBoolean("bioLock", true) && bioSupported(); }

    interface Done { void ok(boolean success); }

    void authenticate(String subtitle, Done done) {
        if (!bioSupported()) { done.ok(true); return; }
        if (prompting) return;
        prompting = true;
        BiometricPrompt.Builder b = new BiometricPrompt.Builder(this).setTitle("كشف العمال").setSubtitle(subtitle);
        if (Build.VERSION.SDK_INT >= 30) b.setAllowedAuthenticators(AUTH);
        else if (Build.VERSION.SDK_INT == 29) b.setDeviceCredentialAllowed(true);
        else b.setNegativeButton("إلغاء", getMainExecutor(), (d, w) -> { prompting = false; done.ok(false); });
        b.build().authenticate(new CancellationSignal(), getMainExecutor(), new BiometricPrompt.AuthenticationCallback() {
            @Override public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult r) { if (prompting) { prompting = false; done.ok(true); } }
            @Override public void onAuthenticationError(int code, CharSequence msg) { if (prompting) { prompting = false; done.ok(false); } }
        });
    }

    void unlock() {
        authenticate("افتح البرنامج بالبصمة", ok -> {
            if (ok) { unlocked = true; web.setVisibility(View.VISIBLE); }
            else finish();
        });
    }

    @Override
    protected void onStop() { super.onStop(); if (unlocked) leftAt = System.currentTimeMillis(); }

    @Override
    protected void onRestart() {
        super.onRestart();
        if (bioLockOn() && unlocked && leftAt > 0 && System.currentTimeMillis() - leftAt > RELOCK_MS) {
            unlocked = false; web.setVisibility(View.INVISIBLE); unlock();
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req == FILE_REQ && fileCb != null) {
            Uri[] r = null;
            if (res == RESULT_OK) {
                if (data != null && data.getData() != null) r = new Uri[]{data.getData()};
                else if (photo != null && photo.length() > 0) r = new Uri[]{uriOf(photo)};
            }
            fileCb.onReceiveValue(r);
            fileCb = null;
            return;
        }
        super.onActivityResult(req, res, data);
    }

    // زرار الرجوع: يقفل الشاشة المفتوحة، وبعدين يرجع للرئيسية، وبعدين يخرج
    @Override
    public void onBackPressed() {
        web.evaluateJavascript("!!(window.onBack&&onBack())", v -> { if (!"true".equals(v)) finish(); });
    }

    @Override
    protected void onSaveInstanceState(Bundle o) { super.onSaveInstanceState(o); web.saveState(o); }
}

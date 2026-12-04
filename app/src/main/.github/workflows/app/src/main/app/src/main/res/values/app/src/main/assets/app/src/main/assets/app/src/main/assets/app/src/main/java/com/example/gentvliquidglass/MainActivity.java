package com.example.gentvliquidglass;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean started = false;

    public class AppBridge {
        // Lista os apps realmente instalados (nome, pacote e ícone em base64).
        @JavascriptInterface public String getApps() {
            JSONArray arr = new JSONArray();
            try {
                PackageManager pm = getPackageManager();
                Set<String> seen = new HashSet<>();
                seen.add(getPackageName());
                String[] cats = {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER};
                for (String cat : cats) {
                    Intent q = new Intent(Intent.ACTION_MAIN).addCategory(cat);
                    for (ResolveInfo r : pm.queryIntentActivities(q, 0)) {
                        String pkg = r.activityInfo.packageName;
                        if (!seen.add(pkg)) continue;
                        JSONObject o = new JSONObject();
                        o.put("name", String.valueOf(r.loadLabel(pm)));
                        o.put("pkg", pkg);
                        arr.put(o);
                    }
                }
            } catch (Exception ignored) { }
            return arr.toString();
        }
        // Imagem de um app: banner de TV (16:9) se existir, senão o ícone. Formato: "B|data:..." ou "I|data:..."
        @JavascriptInterface public String getImage(String pkg) {
            try {
                PackageManager pm = getPackageManager();
                Drawable d = null;
                Intent li = pm.getLeanbackLaunchIntentForPackage(pkg);
                if (li != null && li.getComponent() != null) d = pm.getActivityBanner(li.getComponent());
                if (d == null) d = pm.getApplicationBanner(pkg);
                if (d != null) return "B|" + toBase64(d, 320, 180);
                return "I|" + toBase64(pm.getApplicationIcon(pkg), 96, 96);
            } catch (Exception e) { return ""; }
        }
        @JavascriptInterface public void openPackage(String pkg) {
            runOnUiThread(() -> launchPackage(pkg));
        }
        @JavascriptInterface public void openSettings() {
            runOnUiThread(() -> {
                try {
                    Intent i = new Intent(Settings.ACTION_SETTINGS);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Não foi possível abrir as configurações.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private String toBase64(Drawable d, int w, int h) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        d.setBounds(0, 0, w, h);
        d.draw(c);
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        bmp.compress(Bitmap.CompressFormat.PNG, 90, bos);
        return "data:image/png;base64," + Base64.encodeToString(bos.toByteArray(), Base64.NO_WRAP);
    }

    private void launchPackage(String pkg) {
        Intent intent = getPackageManager().getLeanbackLaunchIntentForPackage(pkg);
        if (intent == null) intent = getPackageManager().getLaunchIntentForPackage(pkg);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Aplicativo não encontrado.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        webView = new WebView(this);
        setContentView(webView);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        webView.addJavascriptInterface(new AppBridge(), "Android");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/index.html");
    }

    // Atualiza a lista quando o usuário volta (apps instalados/removidos).
    @Override protected void onResume() {
        super.onResume();
        if (started && webView != null) webView.evaluateJavascript("window.loadApps&&loadApps()", null);
        started = true;
    }

    // Launcher: o botão Voltar não deve fechar a tela inicial.
    @Override public void onBackPressed() { }

    @Override protected void onDestroy() {
        if (webView != null) { webView.destroy(); webView = null; }
        super.onDestroy();
    }
}

package com.flowbudget.app;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private String pendingCsv;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @Override
    public void onBackPressed() {
        web.evaluateJavascript(
            "(function(){var m=['editModal','budgetModal','confirmModal'].map(function(i){return document.getElementById(i)})"
            + ".filter(function(e){return e&&!e.classList.contains('hidden')});m.forEach(closeModal);return m.length>0})()",
            r -> { if (!"true".equals(r)) finish(); });
    }

    private class Bridge {
        private SharedPreferences prefs() { return getSharedPreferences("flowbudget", MODE_PRIVATE); }

        @JavascriptInterface
        public String getItem(String k) { return prefs().getString(k, null); }

        @JavascriptInterface
        public void setItem(String k, String v) { prefs().edit().putString(k, v).apply(); }

        @JavascriptInterface
        public void saveCsv(String name, String csv) {
            runOnUiThread(() -> {
                pendingCsv = csv;
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                i.addCategory(Intent.CATEGORY_OPENABLE);
                i.setType("text/csv");
                i.putExtra(Intent.EXTRA_TITLE, name);
                startActivityForResult(i, 1);
            });
        }
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        if (req != 1 || res != RESULT_OK || data == null || pendingCsv == null) return;
        Uri uri = data.getData();
        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            out.write(pendingCsv.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Файл сохранён", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось сохранить файл", Toast.LENGTH_LONG).show();
        }
    }
}

package com.dsh.schedule;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    private WebView webView;

    /** 同步键值存储，数据落在 SharedPreferences，避免 file:// 下 localStorage 不稳定。 */
    public static class Store {
        private final SharedPreferences sp;
        private final Context ctx;
        public Store(SharedPreferences sp, Context ctx) {
            this.sp = sp;
            this.ctx = ctx;
        }

        @JavascriptInterface
        public String get(String key) {
            return sp.getString(key, null);
        }

        @JavascriptInterface
        public void set(String key, String value) {
            sp.edit().putString(key, value).apply();
            ScheduleWidgetProvider.refresh(ctx);
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(0xFFFDFCF9);
            getWindow().setNavigationBarColor(0xFFF7F4EE);
        }
        if (Build.VERSION.SDK_INT >= 23) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }

        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setAllowFileAccess(true);
        ws.setAllowContentAccess(true);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(
                new Store(getSharedPreferences("schedule_store", MODE_PRIVATE), getApplicationContext()),
                "AndroidStore");

        String tab = getIntent() == null ? null : getIntent().getStringExtra("tab");
        String url = "file:///android_asset/index.html";
        if ("reward".equals(tab) || "memo".equals(tab)) {
            url += "#tab=" + tab;
        }
        webView.loadUrl(url);
        setContentView(webView);
        ScheduleWidgetProvider.refresh(this);
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

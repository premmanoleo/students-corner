package in.studentscorner.app;

// ===== Students Corner app: shows the website inside the app =====
// Online  -> loads the live website (always latest).
// Offline -> loads the copy of the website saved inside the app.
// Call / WhatsApp / Maps links open the phone's own apps.

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {

    // Live website address (change here if the website moves)
    static final String LIVE_URL = "https://premmanoleo.github.io/students-corner/";
    // Copy of the website inside the app
    static final String OFFLINE_URL = "file:///android_asset/site/index.html";

    private WebView web;
    private boolean usingOffline = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0a3d62"));   // navy status bar

        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                String u = req.getUrl().toString();
                // Pages of our own website stay inside the app
                if (u.startsWith(LIVE_URL) || u.startsWith("file:///android_asset/")) return false;
                // Everything else (call, WhatsApp, maps, other sites) opens in the phone's apps
                try { startActivity(new Intent(Intent.ACTION_VIEW, req.getUrl())); } catch (Exception ignored) {}
                return true;
            }
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) goOffline();
            }
            @Override
            public void onReceivedHttpError(WebView v, WebResourceRequest req, WebResourceResponse res) {
                if (req.isForMainFrame() && res.getStatusCode() >= 400) goOffline();
            }
        });

        if (savedInstanceState != null) web.restoreState(savedInstanceState);
        else if (isOnline()) web.loadUrl(LIVE_URL);
        else goOffline();
    }

    private void goOffline() {
        if (usingOffline) return;
        usingOffline = true;
        web.loadUrl(OFFLINE_URL);
    }

    @SuppressWarnings("deprecation")
    private boolean isOnline() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo n = cm == null ? null : cm.getActiveNetworkInfo();
        return n != null && n.isConnected();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

    @Override
    public void onBackPressed() {                     // phone Back button goes back in the page first
        if (web.canGoBack()) web.goBack(); else super.onBackPressed();
    }
}

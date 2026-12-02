package com.qiang.stockh5;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

/**
 * 自用套壳：一个全屏 WebView 加载自己的股票分析 H5。
 *
 * 为什么不做原生界面：整个应用就是那套 H5，套壳能保证"改页面不用重新发版"——
 * 服务器更新了，手机上刷新一下就是新的。
 *
 * 几个刻意的取舍：
 * - 不加地址栏/工具栏：全屏才是装 App 的意义，导航用页面自带的底部 TabBar。
 * - 站内链接留在 WebView，站外链接（研报 PDF、其他站）交给系统浏览器，
 *   否则 WebView 里会变成一个既没有地址栏也没有返回能力的死胡同。
 * - 保留 Cookie：登录态存在 CookieManager 里，否则每次打开都要重新登录。
 * - 加载失败给一张可点的提示页，而不是白屏 —— 家里 WiFi 断了是最常见的情况。
 */
public class MainActivity extends Activity {

    private WebView web;
    private String home;
    private TextView offline;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        home = getString(R.string.start_url);

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#F7F5F3"));

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(true);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        // 自用环境里混用 http/https 资源不该被拦（页面本身是 http 时尤其明显）
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setUserAgentString(s.getUserAgentString() + " StockH5App/1.0");

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest req) {
                Uri u = req.getUrl();
                String host = u.getHost() == null ? "" : u.getHost();
                String homeHost = Uri.parse(home).getHost();
                boolean sameHost = homeHost != null && homeHost.equalsIgnoreCase(host);
                if (sameHost) {
                    return false;               // 站内：留在 WebView
                }
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, u));
                } catch (Exception ignored) {
                }
                return true;                    // 站外：交给系统浏览器
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                hideOffline();
                CookieManager.getInstance().flush();
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req.isForMainFrame()) {
                    showOffline();
                }
            }
        });

        root.addView(web, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        setContentView(root);
        web.loadUrl(home);
    }

    private void showOffline() {
        if (offline != null) {
            return;
        }
        offline = new TextView(this);
        offline.setGravity(Gravity.CENTER);
        offline.setBackgroundColor(Color.parseColor("#F7F5F3"));
        offline.setTextColor(Color.parseColor("#221F20"));
        offline.setTextSize(15);
        offline.setText("连不上服务器\n\n" + home + "\n\n检查网络后点这里重试");
        offline.setPadding(48, 48, 48, 48);
        offline.setOnClickListener(v -> {
            hideOffline();
            web.loadUrl(home);
        });
        ((ViewGroup) web.getParent()).addView(offline, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void hideOffline() {
        if (offline == null) {
            return;
        }
        ViewGroup p = (ViewGroup) offline.getParent();
        if (p != null) {
            p.removeView(offline);
        }
        offline = null;
    }

    @Override
    public void onBackPressed() {
        // 先走网页历史，退到底了才退出 App —— 和浏览器的手感一致
        if (web != null && web.canGoBack()) {
            web.goBack();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (web != null) {
            web.onPause();
        }
        CookieManager.getInstance().flush();     // 登录态落盘
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) {
            web.onResume();
        }
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}

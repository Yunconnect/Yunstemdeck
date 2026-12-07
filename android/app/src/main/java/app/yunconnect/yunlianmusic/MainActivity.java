package app.yunconnect.yunlianmusic;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.CookieManager;
import android.webkit.DownloadListener;
import android.webkit.SslErrorHandler;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.URLUtil;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.net.http.SslError;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/** Android companion shell for the existing YunLian Music server. */
public final class MainActivity extends Activity {
    private static final int REQUEST_PICK_FILE = 4107;
    private static final String PREFS = "yunlian_music";
    private static final String PREF_SERVER_URL = "server_url";

    private WebView webView;
    private TextView connectionStatus;
    private ValueCallback<Uri[]> fileChooserCallback;
    private String serverUrl = "";
    private String serverHost = "";
    private final Set<String> sslApprovedHosts = new HashSet<>();

    @Override
    @SuppressLint("SetJavaScriptEnabled")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        buildScreen();

        webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(true);
        settings.setJavaScriptCanOpenWindowsAutomatically(false);
        settings.setSupportMultipleWindows(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSafeBrowsingEnabled(true);
        webView.setWebViewClient(new CompanionWebViewClient());
        webView.setWebChromeClient(new CompanionWebChromeClient());
        webView.setDownloadListener(new CompanionDownloadListener());
        webView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG);

        LinearLayout root = findViewById(android.R.id.content).findViewWithTag("root");
        root.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        serverUrl = getPreferences(MODE_PRIVATE).getString(PREF_SERVER_URL, "");
        if (serverUrl.isEmpty()) {
            showServerDialog(true);
        } else {
            updateConnectionStatus();
            loadMobilePage();
        }
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setTag("root");
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFFFFFFFF);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(8), dp(12), dp(8));
        header.setBackgroundColor(0xFFF8F9FC);

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        titles.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = new TextView(this);
        title.setText("云联音乐");
        title.setTextColor(0xFF172033);
        title.setTextSize(18);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        titles.addView(title);

        connectionStatus = new TextView(this);
        connectionStatus.setText("尚未连接服务器");
        connectionStatus.setTextColor(0xFF657087);
        connectionStatus.setTextSize(11);
        titles.addView(connectionStatus);
        header.addView(titles, new LinearLayout.LayoutParams(0, dp(44), 1f));

        Button settings = new Button(this);
        settings.setText("服务器");
        settings.setTextSize(13);
        settings.setAllCaps(false);
        settings.setMinHeight(dp(40));
        settings.setOnClickListener(v -> showServerDialog(false));
        header.addView(settings, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(44)));

        root.addView(header, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(60)));
        setContentView(root);
    }

    private void showServerDialog(boolean firstRun) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(serverUrl);
        input.setHint("例如：http://192.168.1.20:8000");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_URI);
        int horizontal = dp(24);
        LinearLayout container = new LinearLayout(this);
        container.setPadding(horizontal, dp(8), horizontal, 0);
        container.addView(input, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("连接云联音乐服务器")
                .setMessage("请输入已运行的云联音乐服务端地址。Android 版是伴侣客户端，音轨分离仍由服务端完成。\n\n建议使用 HTTPS；HTTP 连接未加密，部分浏览器功能可能受限。")
                .setView(container)
                .setNegativeButton(firstRun ? "稍后设置" : "取消", (d, which) -> {
                    if (firstRun && serverUrl.isEmpty()) {
                        Toast.makeText(this, "请先启动服务端，再连接服务器地址。", Toast.LENGTH_LONG).show();
                    }
                })
                .setPositiveButton("连接", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> validateAndConnect(input.getText().toString(), dialog)));
        dialog.getWindow();
        dialog.show();
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
    }

    private void validateAndConnect(String raw, AlertDialog parentDialog) {
        String candidate = raw == null ? "" : raw.trim();
        Uri uri;
        try {
            uri = Uri.parse(candidate);
        } catch (Exception ex) {
            toast("服务器地址无效，请检查后重试。");
            return;
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
        String path = uri.getPath() == null ? "" : uri.getPath();
        if (!(scheme.equals("http") || scheme.equals("https"))
                || uri.getHost() == null || uri.getHost().trim().isEmpty()
                || uri.getUserInfo() != null
                || !(path.isEmpty() || path.equals("/"))
                || uri.getQuery() != null || uri.getFragment() != null) {
            toast("请输入服务器根地址，例如 https://music.example.com 或 http://192.168.1.20:8000");
            return;
        }
        String normalized = scheme + "://" + uri.getAuthority();
        if (scheme.equals("http")) {
            new AlertDialog.Builder(this)
                    .setTitle("连接未加密的服务器？")
                    .setMessage("HTTP 不会加密网络传输。仅在可信的本地网络中使用，继续连接？")
                    .setNegativeButton("返回修改", null)
                    .setPositiveButton("仍然连接", (d, which) -> {
                        parentDialog.dismiss();
                        saveAndLoad(normalized);
                    }).show();
        } else {
            parentDialog.dismiss();
            saveAndLoad(normalized);
        }
    }

    private void saveAndLoad(String value) {
        serverUrl = value;
        Uri uri = Uri.parse(serverUrl);
        serverHost = uri.getHost() == null ? "" : uri.getHost();
        getPreferences(MODE_PRIVATE).edit().putString(PREF_SERVER_URL, serverUrl).apply();
        updateConnectionStatus();
        loadMobilePage();
    }

    private void updateConnectionStatus() {
        if (connectionStatus != null) {
            connectionStatus.setText(serverUrl.isEmpty() ? "尚未连接服务器" : serverHost);
        }
    }

    private void loadMobilePage() {
        if (webView == null || serverUrl.isEmpty()) return;
        webView.loadUrl(serverUrl + "/?ui=mobile");
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private final class CompanionWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri destination = request.getUrl();
            String host = destination.getHost();
            String scheme = destination.getScheme();
            if (host != null && host.equalsIgnoreCase(serverHost)
                    && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme))) {
                return false;
            }
            if ("about".equalsIgnoreCase(scheme)) return false;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, destination));
            } catch (ActivityNotFoundException ex) {
                toast("没有可打开此链接的应用。");
            }
            return true;
        }

        @Override
        public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
            Uri uri = Uri.parse(error.getUrl());
            String host = uri.getHost() == null ? "未知主机" : uri.getHost();
            if (sslApprovedHosts.contains(host)) {
                handler.proceed();
                return;
            }
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("服务器证书无法验证")
                    .setMessage("无法验证“" + host + "”的 HTTPS 证书。只有在确认这是你自己的可信服务器时才继续。允许后仅在本次运行期间信任该主机。")
                    .setNegativeButton("取消连接", (d, which) -> handler.cancel())
                    .setPositiveButton("仍然继续", (d, which) -> {
                        sslApprovedHosts.add(host);
                        handler.proceed();
                    })
                    .setOnCancelListener(d -> handler.cancel())
                    .show();
        }

        @Override
        public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
            if (request.isForMainFrame()) {
                toast("无法连接服务器。请检查手机与服务端的网络，并确认地址和端口正确。可点右上角“服务器”修改地址。");
            }
        }
    }

    private final class CompanionWebChromeClient extends WebChromeClient {
        @Override
        public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                         FileChooserParams params) {
            if (fileChooserCallback != null) fileChooserCallback.onReceiveValue(null);
            fileChooserCallback = callback;
            Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("*/*");
            intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"audio/*", "video/*"});
            try {
                startActivityForResult(intent, REQUEST_PICK_FILE);
                return true;
            } catch (ActivityNotFoundException ex) {
                fileChooserCallback = null;
                callback.onReceiveValue(null);
                toast("设备上没有可用的文件选择器。");
                return false;
            }
        }
    }

    private final class CompanionDownloadListener implements DownloadListener {
        @Override
        public void onDownloadStart(String url, String userAgent, String contentDisposition,
                                    String mimeType, long contentLength) {
            try {
                DownloadManager manager = (DownloadManager) getSystemService(Context.DOWNLOAD_SERVICE);
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(url));
                String fileName = URLUtil.guessFileName(url, contentDisposition, mimeType);
                request.setTitle(fileName == null ? "云联音乐下载" : fileName);
                request.setDescription("正在下载音频文件");
                request.setMimeType(mimeType);
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalFilesDir(MainActivity.this,
                        Environment.DIRECTORY_DOWNLOADS,
                        fileName == null || fileName.isEmpty() ? "yunlian-music-download" : fileName);
                if (userAgent != null) request.addRequestHeader("User-Agent", userAgent);
                String cookies = CookieManager.getInstance().getCookie(url);
                if (cookies != null) request.addRequestHeader("Cookie", cookies);
                manager.enqueue(request);
                toast("已开始下载。完成后可在通知或下载目录中查看。");
            } catch (Exception ex) {
                toast("无法开始下载，请稍后重试。");
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_PICK_FILE && fileChooserCallback != null) {
            Uri[] result = null;
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                result = new Uri[]{data.getData()};
            }
            fileChooserCallback.onReceiveValue(result);
            fileChooserCallback = null;
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (fileChooserCallback != null) {
            fileChooserCallback.onReceiveValue(null);
            fileChooserCallback = null;
        }
        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}

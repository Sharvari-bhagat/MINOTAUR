package com.example.minotaur;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;

public class CalculatorActivity extends AppCompatActivity {

    private WebView webView;
    private ProgressBar progressBar;
    private Button btnFD, btnSIP, btnMF;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        // Bind views
        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress);
        btnFD = findViewById(R.id.btnFD);
        btnSIP = findViewById(R.id.btnSIP);
        btnMF = findViewById(R.id.btnMF);

        // WebView settings
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient());

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    progressBar.setVisibility(ProgressBar.VISIBLE);
                    progressBar.setProgress(newProgress);
                } else {
                    progressBar.setVisibility(ProgressBar.GONE);
                }
            }
        });


        loadAsset("fd.html");

        // Button listeners
        btnFD.setOnClickListener(v -> loadAsset("fd.html"));
        btnSIP.setOnClickListener(v -> loadAsset("sip.html"));
        btnMF.setOnClickListener(v -> loadAsset("mf.html"));
    }

    private void loadAsset(String assetFile) {
        webView.loadUrl("file:///android_asset/" + assetFile);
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

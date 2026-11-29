package com.tripolil2test;


import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

public class HelpActivity extends AppCompatActivity {
    Button btnDismiss;
    WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        webView = (WebView) findViewById(R.id.webView);

        WebSettings webSetting = webView.getSettings();
        webSetting.setBuiltInZoomControls(true);
        webSetting.setDisplayZoomControls(false);
        // The help pages are static HTML: JavaScript is not needed
        webSetting.setJavaScriptEnabled(false);

        webView.setWebViewClient(new WebViewClient());

        // Help page in the language displayed by the application (forced language or phone language)
        webView.loadUrl("file:///android_asset/" + getHelpFileName());

        btnDismiss = (Button) findViewById(R.id.butClose);
        btnDismiss.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();      //exit the help activity
            }
        });
    }

    private String getHelpFileName() {
        switch (MainConfigApplication.getDisplayedLanguage(this)) {
            case "fr":
                return "help_fr.html";
            case "es":
                return "help_es.html";
            default:
                return "help.html";
        }
    }
}

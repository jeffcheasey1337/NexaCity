package com.nexacity.app.services;
import android.os.Bundle;
import android.webkit.*;
import androidx.appcompat.app.AppCompatActivity;
import com.nexacity.app.R;
public class WebPaymentActivity extends AppCompatActivity {
    public static final String EXTRA_URL = "url";
    @Override protected void onCreate(Bundle s) {
        super.onCreate(s);
        setContentView(R.layout.activity_web_payment);
        String url = getIntent().getStringExtra(EXTRA_URL);
        WebView wv = findViewById(R.id.webView);
        if (wv != null && url != null) {
            wv.getSettings().setJavaScriptEnabled(true);
            wv.loadUrl(url);
        }
    }
}
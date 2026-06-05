package com.a.sukatmoto;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

@SuppressLint("CustomSplashScreen")
public class SplashActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView tvStatus, tvOk;
    private int progressStatus = 0;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progressBar = findViewById(R.id.splash_progress);
        tvStatus = findViewById(R.id.tv_loading_status);
        tvOk = findViewById(R.id.tv_loading_ok);

        startLoading();
    }

    private void startLoading() {
        new Thread(() -> {
            while (progressStatus < 100) {
                progressStatus += 1;
                handler.post(() -> {
                    progressBar.setProgress(progressStatus);
                    if (progressStatus == 30) {
                        tvStatus.setText("LOADING DATABASE...");
                    } else if (progressStatus == 60) {
                        tvStatus.setText("CALIBRATING CALCULATORS...");
                    } else if (progressStatus == 90) {
                        tvStatus.setText("SYSTEM READY");
                        tvOk.setVisibility(View.VISIBLE);
                    }
                });
                try {
                    Thread.sleep(30);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
            handler.postDelayed(() -> {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            }, 500);
        }).start();
    }
}

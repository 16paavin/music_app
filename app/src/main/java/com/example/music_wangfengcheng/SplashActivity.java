package com.example.music_wangfengcheng;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class SplashActivity extends AppCompatActivity {

    private PreferenceManager preferenceManager;
    private ImageView logoImageView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        logoImageView = findViewById(R.id.ic_music_logo);
        preferenceManager = new PreferenceManager(this);

        // 播放logo动画
        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        logoImageView.startAnimation(fadeIn);

        // 检查是否已经同意隐私协议
        if (preferenceManager.isPrivacyAccepted()) {
            new Handler().postDelayed(this::startMainActivity, 1500);
        } else {
            new Handler().postDelayed(this::showPrivacyPolicy, 1500);
        }
    }

    private void showPrivacyPolicy() {
        PrivacyFragment privacyFragment = new PrivacyFragment();
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(android.R.id.content, privacyFragment);
        transaction.commit();
    }

    private void startMainActivity() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        finish();
    }
}
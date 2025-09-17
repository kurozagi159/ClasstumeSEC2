package com.example.myproj3k;

// --- 1. เพิ่ม import ที่จำเป็น ---
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_TIME_OUT = 5000; // 5 วินาที
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash_screen);

        progressBar = findViewById(R.id.progressBar);

        // --- 2. เพิ่มโค้ดสร้าง Channel และขอสิทธิ์เข้ามาที่นี่ ---
        Log.d("SplashActivity", "Activity created. Setting up notifications...");
        createNotificationChannel();
        requestNotificationPermission();
        // --------------------------------------------------

        new Handler().postDelayed(() -> {
            progressBar.setVisibility(View.GONE);

            Intent intent = new Intent(SplashActivity.this, MainActivity1.class);
            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_up, R.anim.slide_out_up);
            finish();
        }, SPLASH_TIME_OUT);
    }


    // --- 3. เพิ่ม 2 เมธอดนี้เข้ามาในคลาส SplashActivity ---

    /**
     * สร้าง Notification Channel (จำเป็นสำหรับ Android 8.0 Oreo ขึ้นไป)
     * การตั้งค่า IMPORTANCE_HIGH ที่นี่ คือหัวใจของ Heads-Up Notification
     */
    private void createNotificationChannel() {
        // ตรวจสอบว่าแอปกำลังทำงานบน Android 8.0 หรือสูงกว่า
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Schedule Notifications";
            String description = "Channel for class schedule alerts";

            // ตั้งค่าความสำคัญเป็น HIGH เพื่อให้รองรับ Heads-Up Notification
            int importance = NotificationManager.IMPORTANCE_HIGH;

            NotificationChannel channel = new NotificationChannel("schedule_notification_channel", name, importance);
            channel.setDescription(description);

            // ลงทะเบียน Channel กับระบบ
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
            Log.d("SplashActivity", "Notification channel created with HIGH importance.");
        }
    }

    /**
     * ขออนุญาตส่ง Notification (จำเป็นสำหรับ Android 13 Tiramisu ขึ้นไป)
     */
    private void requestNotificationPermission() {
        // ตรวจสอบว่าแอปกำลังทำงานบน Android 13 หรือสูงกว่า
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // ตรวจสอบว่าแอปยังไม่เคยได้รับอนุญาต
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                // ถ้ายังไม่ได้รับอนุญาต ให้แสดงหน้าต่างขออนุญาต
                Log.d("SplashActivity", "Permission not granted. Requesting POST_NOTIFICATIONS permission.");
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            } else {
                Log.d("SplashActivity", "POST_NOTIFICATIONS permission has already been granted.");
            }
        }
    }
}

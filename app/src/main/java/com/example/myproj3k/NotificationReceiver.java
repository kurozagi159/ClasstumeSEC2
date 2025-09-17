package com.example.myproj3k;

import android.Manifest;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationReceiver extends BroadcastReceiver {

    private static final String TAG = "NotificationReceiver";

    // ค่าคงที่สำหรับรับข้อมูลจาก Intent
    public static final String NOTIFICATION_TITLE = "notification_title";
    public static final String NOTIFICATION_CONTENT = "notification_content";
    public static final String NOTIFICATION_ID = "notification_id";
    public static final String CHANNEL_ID = "schedule_notification_channel"; // ต้องเป็น ID เดียวกับที่สร้างใน SplashActivity

    @Override
    public void onReceive(Context context, Intent intent) {
        // เมื่อ Receiver ถูกปลุกโดย AlarmManager โค้ดในนี้จะทำงาน
        Log.d(TAG, "onReceive: Alarm triggered. Preparing notification.");

        // ดึงข้อมูลที่ส่งมาจากตอนตั้งค่า Alarm
        String title = intent.getStringExtra(NOTIFICATION_TITLE);
        String content = intent.getStringExtra(NOTIFICATION_CONTENT);
        int notificationId = intent.getIntExtra(NOTIFICATION_ID, 0); // ใช้ ID ที่ไม่ซ้ำกันสำหรับแต่ละ Notification

        // ตั้งค่าว่าเมื่อกดที่ Notification แล้วจะให้เปิดหน้าไหน (ในที่นี้คือ MainActivity1)
        Intent mainIntent = new Intent(context, MainActivity1.class);
        mainIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, notificationId, mainIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // สร้าง Notification
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // ไอคอน Notification (ต้องมีในโปรเจกต์)
                .setContentTitle(title)
                .setContentText(content)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // ตั้งเป็น High เพื่อให้เด้งขึ้นมาบนจอ
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // ให้ Notification หายไปเมื่อกด

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);

        // ตรวจสอบ Permission ก่อนแสดง Notification (สำคัญมาก)
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "onReceive: POST_NOTIFICATIONS permission not granted. Cannot show notification.");
            // ในกรณีที่ User ไม่ได้ให้สิทธิ์ เราจะไม่สามารถแสดง Notification ได้
            return;
        }

        // แสดง Notification
        notificationManager.notify(notificationId, builder.build());
        Log.d(TAG, "onReceive: Notification sent with ID: " + notificationId);
    }
}

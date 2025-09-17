package com.example.myproj3k;

import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public class MyFirebaseMessagingService extends FirebaseMessagingService {

    private static final String TAG = "MyFirebaseMsgService";
    private static final String CHANNEL_ID = "schedule_notification_channel"; // ต้องเป็น ID เดียวกับที่สร้างใน SplashActivity

    /**
     * เมธอดนี้จะถูกเรียกเมื่อมี Token ใหม่ถูกสร้างขึ้น หรือมีการอัปเดต Token
     * Token นี้คือ "ที่อยู่" ของแอปในเครื่องนี้ สำหรับให้ Firebase ส่งข้อความมาหา
     */
    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "Refreshed token: " + token);

        // คุณสามารถส่ง Token นี้ไปเก็บที่เซิร์ฟเวอร์ของคุณได้ถ้าต้องการ
        // เพื่อให้สามารถส่งข้อความหาผู้ใช้รายคนได้ในอนาคต
    }

    /**
     * เมธอดนี้จะถูกเรียกเมื่อแอปได้รับข้อความ Push Notification จาก Firebase
     * (จะทำงานเมื่อแอปอยู่เบื้องหน้า (Foreground) หรือบางครั้งเมื่ออยู่เบื้องหลัง)
     */
    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);

        // ตรวจสอบว่าข้อความที่ได้รับมีส่วนของ "notification" หรือไม่
        if (remoteMessage.getNotification() != null) {
            String title = remoteMessage.getNotification().getTitle();
            String body = remoteMessage.getNotification().getBody();

            Log.d(TAG, "Message Notification Title: " + title);
            Log.d(TAG, "Message Notification Body: " + body);

            // เรียกเมธอดเพื่อสร้างและแสดง Notification บนจอ
            showNotification(title, body);
        }
    }

    /**
     * สร้างและแสดงผล Notification บนหน้าจอ
     */
    private void showNotification(String title, String body) {
        // ตั้งค่าว่าเมื่อกดที่ Notification แล้วจะให้เปิดหน้า MainActivity1
        Intent intent = new Intent(this, MainActivity1.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        // สร้าง Notification ด้วย Builder
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground) // ควรเปลี่ยนเป็นไอคอนเฉพาะของ Notification
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_HIGH) // ทำให้เป็น Heads-Up
                .setContentIntent(pendingIntent)
                .setAutoCancel(true); // ให้ Notification หายไปเมื่อกด

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        // ตรวจสอบ Permission ก่อนแสดง Notification (จำเป็นมาก!)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            Log.e(TAG, "Cannot show notification because POST_NOTIFICATIONS permission is not granted.");
            return; // หยุดทำงานถ้าไม่มีสิทธิ์
        }

        // แสดง Notification โดยใช้ ID ที่ไม่ซ้ำกัน (ในที่นี้ใช้เวลาปัจจุบันเป็น ID)
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
}

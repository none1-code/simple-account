package com.example.accounting;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;

/**
 * 提醒管理器：负责注册和取消定时提醒（独立于账单）
 */
public class RemindManager {
    private static RemindManager instance;
    private final Context context;
    private final AlarmManager alarmManager;

    private RemindManager(Context context) {
        this.context = context.getApplicationContext();
        this.alarmManager = (AlarmManager) this.context.getSystemService(Context.ALARM_SERVICE);
    }

    public static synchronized RemindManager getInstance(Context context) {
        if (instance == null) {
            instance = new RemindManager(context);
        }
        return instance;
    }

    public boolean hasExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return alarmManager.canScheduleExactAlarms();
        }
        return true;
    }

    public void requestExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent intent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).startActivity(intent);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
            }
        }
    }

    /**
     * 注册定时提醒
     */
    public void scheduleRemind(int remindId, long remindTime, String title, String content) {
        if (remindTime <= System.currentTimeMillis()) {
            Toast.makeText(context, "提醒时间不能早于当前时间", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!hasExactAlarmPermission()) {
            Toast.makeText(context, "需要开启「闹钟和提醒」权限才能准时提醒", Toast.LENGTH_LONG).show();
            requestExactAlarmPermission();
            return;
        }

        Intent intent = new Intent(context, RemindReceiver.class);
        intent.putExtra(RemindReceiver.EXTRA_REMIND_ID, remindId);
        intent.putExtra(RemindReceiver.EXTRA_TITLE, title);
        intent.putExtra(RemindReceiver.EXTRA_CONTENT, content);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                remindId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        try {
            // 使用 setExactAndAllowWhileIdle 保证在 Doze/省电模式下也能触发
            // 注意：不能用 setAlarmClock，因为它的 AlarmClockInfo.showIntent 必须是 Activity，
            //      传入 BroadcastReceiver 会导致后台时闹钟被系统丢弃
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    remindTime,
                    pendingIntent
            );
        } catch (SecurityException e) {
            Toast.makeText(context, "设置提醒失败，请检查闹钟权限", Toast.LENGTH_SHORT).show();
        }
    }

    public void cancelRemind(int remindId) {
        Intent intent = new Intent(context, RemindReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                remindId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        alarmManager.cancel(pendingIntent);
        pendingIntent.cancel();
    }

    /**
     * 提前创建通知渠道，提升通知可见性（振动、绕过免打扰、锁屏可见）。
     * 应在 Application 或 MainActivity.onCreate 中调用一次即可。
     */
    public static void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    RemindReceiver.CHANNEL_ID,
                    "提醒通知",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("记账提醒事务通知");
            channel.enableVibration(true);
            channel.setBypassDnd(true);
            channel.setLockscreenVisibility(NotificationCompat.VISIBILITY_PUBLIC);

            NotificationManager nm = context.getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }
}

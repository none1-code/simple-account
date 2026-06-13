package com.example.accounting;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * 提醒事件总线：当闹钟触发时，RemindReceiver 通过此类通知前台 Activity 弹出提醒对话框。
 * <p>
 * 使用方式：
 * - Activity 在 onStart() 中调用 register()，在 onStop() 中调用 unregister()
 * - RemindReceiver 在 onReceive() 中调用 post()
 */
public class RemindEventBus {

    /** 提醒事件数据 */
    public static class RemindEvent {
        public final int remindId;
        public final String title;
        public final String content;

        public RemindEvent(int remindId, String title, String content) {
            this.remindId = remindId;
            this.title = title;
            this.content = content;
        }
    }

    /** 事件监听器接口 */
    public interface RemindEventListener {
        void onRemindFired(@NonNull RemindEvent event);
    }

    @Nullable
    private static volatile RemindEventListener sListener;

    private static final Handler sMainHandler = new Handler(Looper.getMainLooper());

    private RemindEventBus() {
    }

    /**
     * 注册监听器（同一时刻只有一个前台 Activity，只支持单个监听器）
     */
    public static void register(@NonNull RemindEventListener listener) {
        sListener = listener;
    }

    /**
     * 注销监听器
     */
    public static void unregister(@NonNull RemindEventListener listener) {
        if (sListener == listener) {
            sListener = null;
        }
    }

    /**
     * 发送提醒事件（由 RemindReceiver 在主线程调用）
     */
    public static void post(@NonNull RemindEvent event) {
        // 通过 Handler 确保回调在主线程执行（UI 操作安全）
        sMainHandler.post(() -> {
            RemindEventListener listener = sListener;
            if (listener != null) {
                listener.onRemindFired(event);
            }
        });
    }
}

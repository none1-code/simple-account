package com.example.accounting;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * 提醒相关工具：添加对话框、倒计时格式化
 */
public class RemindHelper {

    public interface OnRemindAddedListener {
        void onRemindAdded();
    }

    public static void showAddRemindDialog(AppCompatActivity activity,
                                           BillDatabaseHelper dbHelper,
                                           OnRemindAddedListener listener) {
        AlertDialog.Builder builder = new AlertDialog.Builder(activity);
        builder.setTitle("添加提醒");

        View dialogView = activity.getLayoutInflater().inflate(R.layout.dialog_add_remind, null);
        builder.setView(dialogView);

        EditText etRemindTitle = dialogView.findViewById(R.id.etRemindTitle);
        EditText etRemindContent = dialogView.findViewById(R.id.etRemindContent);
        Button btnSetRemindDateTime = dialogView.findViewById(R.id.btnSetRemindDateTime);
        TextView tvSelectedRemindTime = dialogView.findViewById(R.id.tvSelectedRemindTime);

        final long[] remindTime = {-1};

        btnSetRemindDateTime.setOnClickListener(v ->
                pickRemindDateTime(activity, remindTime, tvSelectedRemindTime));

        builder.setPositiveButton("确定", (dialog, which) -> {
            String title = etRemindTitle.getText().toString().trim();
            String content = etRemindContent.getText().toString().trim();

            if (title.isEmpty()) {
                Toast.makeText(activity, "请输入提醒标题", Toast.LENGTH_SHORT).show();
                return;
            }
            if (content.isEmpty()) {
                Toast.makeText(activity, "请输入提醒内容", Toast.LENGTH_SHORT).show();
                return;
            }
            if (remindTime[0] <= 0) {
                Toast.makeText(activity, "请设置提醒时间", Toast.LENGTH_SHORT).show();
                return;
            }
            if (remindTime[0] <= System.currentTimeMillis()) {
                Toast.makeText(activity, "提醒时间不能早于当前时间", Toast.LENGTH_SHORT).show();
                return;
            }

            RemindRecord remind = new RemindRecord(title, content, remindTime[0]);
            long id = dbHelper.addRemind(remind);

            RemindManager.getInstance(activity).scheduleRemind(
                    (int) id, remindTime[0], title, content);

            Toast.makeText(activity, "提醒设置成功", Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onRemindAdded();
            }
        });

        builder.setNegativeButton("取消", null);
        builder.create().show();
    }

    public static void pickRemindDateTime(Context context, long[] remindTime, TextView tvDisplay) {
        Calendar calendar = Calendar.getInstance();
        if (remindTime[0] > 0) {
            calendar.setTimeInMillis(remindTime[0]);
        }

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                context,
                (view, year, month, dayOfMonth) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(year, month, dayOfMonth);

                    TimePickerDialog timePickerDialog = new TimePickerDialog(
                            context,
                            (timeView, hourOfDay, minute) -> {
                                selectedDate.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                selectedDate.set(Calendar.MINUTE, minute);
                                selectedDate.set(Calendar.SECOND, 0);

                                remindTime[0] = selectedDate.getTimeInMillis();

                                SimpleDateFormat remindSdf = new SimpleDateFormat(
                                        "yyyy年MM月dd日 HH:mm", Locale.getDefault());
                                tvDisplay.setText("将在 " + remindSdf.format(remindTime[0]) + " 提醒您");
                                tvDisplay.setVisibility(View.VISIBLE);
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                    );
                    timePickerDialog.show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    /**
     * 格式化倒计时文本
     */
    public static String formatCountdown(long targetMillis) {
        long diff = targetMillis - System.currentTimeMillis();
        if (diff <= 0) {
            return "即将提醒";
        }

        long totalSeconds = diff / 1000;
        long days = totalSeconds / 86400;
        totalSeconds %= 86400;
        long hours = totalSeconds / 3600;
        totalSeconds %= 3600;
        long minutes = totalSeconds / 60;
        long seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) {
            sb.append(days).append("天 ");
        }
        if (days > 0 || hours > 0) {
            sb.append(hours).append("时 ");
        }
        if (days > 0 || hours > 0 || minutes > 0) {
            sb.append(minutes).append("分 ");
        }
        sb.append(seconds).append("秒");
        return sb.toString();
    }

    public static String formatRemindTime(long targetMillis) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        return sdf.format(targetMillis);
    }
}

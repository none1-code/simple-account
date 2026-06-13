package com.example.accounting;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * 提醒事务页面：展示所有待提醒事务及倒计时
 */
public class RemindActivity extends AppCompatActivity {
    private RecyclerView rvReminds;
    private TextView tvEmpty;
    private FloatingActionButton fabAddRemind;
    private RemindAdapter adapter;
    private BillDatabaseHelper dbHelper;
    private RemindEventBus.RemindEventListener remindEventListener;

    private final Handler countdownHandler = new Handler(Looper.getMainLooper());
    private final Runnable countdownRunnable = new Runnable() {
        @Override
        public void run() {
            if (adapter != null && adapter.getItemCount() > 0) {
                adapter.refreshCountdowns();
            }
            countdownHandler.postDelayed(this, 1000);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_remind);

        dbHelper = new BillDatabaseHelper(this);

        rvReminds = findViewById(R.id.rvReminds);
        tvEmpty = findViewById(R.id.tvEmpty);
        fabAddRemind = findViewById(R.id.fabAddRemind);

        adapter = new RemindAdapter(null, this::showDeleteConfirmDialog);
        rvReminds.setLayoutManager(new LinearLayoutManager(this));
        rvReminds.setAdapter(adapter);

        fabAddRemind.setOnClickListener(v ->
                RemindHelper.showAddRemindDialog(this, dbHelper, this::loadReminds));

        // 初始化提醒事件监听器（App 在前台时弹窗提醒）
        remindEventListener = event -> {
            if (isFinishing() || isDestroyed()) return;
            new AlertDialog.Builder(RemindActivity.this)
                    .setTitle("提醒: " + event.title)
                    .setMessage(event.content)
                    .setPositiveButton("知道了", (d, w) -> loadReminds())
                    .setCancelable(false)
                    .show();
        };

        loadReminds();
    }

    private void loadReminds() {
        List<RemindRecord> reminds = dbHelper.getPendingReminds();
        adapter.updateData(reminds);

        if (reminds.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvReminds.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvReminds.setVisibility(View.VISIBLE);
        }
    }

    private void showDeleteConfirmDialog(RemindRecord remind) {
        new AlertDialog.Builder(this)
                .setTitle("删除提醒")
                .setMessage("确定要删除这条提醒吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    RemindManager.getInstance(this).cancelRemind(remind.getId());
                    dbHelper.deleteRemind(remind.getId());
                    loadReminds();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        RemindEventBus.register(remindEventListener);
    }

    @Override
    protected void onStop() {
        super.onStop();
        RemindEventBus.unregister(remindEventListener);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReminds();
        countdownHandler.post(countdownRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        countdownHandler.removeCallbacks(countdownRunnable);
    }
}

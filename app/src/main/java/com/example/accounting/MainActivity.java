package com.example.accounting;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 主Activity：显示账单列表，支持添加账单和提醒事务
 */
public class MainActivity extends AppCompatActivity {
    private static final int REQUEST_NOTIFICATION_PERMISSION = 1002;

    private Spinner spinnerMonths;
    private ViewPager viewPager;
    private FloatingActionButton fabAdd;
    private android.widget.ImageButton btnRemind;
    private android.widget.ImageButton btnAIAssistant;
    private MonthPagerAdapter pagerAdapter;
    private BillDatabaseHelper dbHelper;
    private List<String> monthsList;
    private ArrayAdapter<String> monthSpinnerAdapter;
    private RemindEventBus.RemindEventListener remindEventListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new BillDatabaseHelper(this);

        // 提前创建通知渠道（避免 RemindReceiver 冷启动时渠道未就绪）
        RemindManager.createNotificationChannel(this);

        // 初始化提醒事件监听器（App 在前台时弹窗提醒）
        remindEventListener = event -> {
            if (isFinishing() || isDestroyed()) return;
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle("提醒: " + event.title)
                    .setMessage(event.content)
                    .setPositiveButton("知道了", null)
                    .setCancelable(false)
                    .show();
        };

        initViews();
        setupSpinner();
        setupViewPager();
        setupFAB();
        setupRemindButton();
        setupAIButton();
        requestRequiredPermissions();

        refreshData();
        initReminders();
    }

    private void initViews() {
        spinnerMonths = findViewById(R.id.spinnerMonths);
        viewPager = findViewById(R.id.viewPager);
        fabAdd = findViewById(R.id.fabAddBill);
        btnRemind = findViewById(R.id.btnRemind);
        btnAIAssistant = findViewById(R.id.btnAIAssistant);
    }

    private void setupSpinner() {
        monthsList = new ArrayList<>();
        monthSpinnerAdapter = new ArrayAdapter<>(this,
                R.layout.spinner_item, monthsList);
        monthSpinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerMonths.setAdapter(monthSpinnerAdapter);

        spinnerMonths.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                if (position < monthsList.size()) {
                    viewPager.setCurrentItem(position);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {
            }
        });
    }

    private void setupViewPager() {
        pagerAdapter = new MonthPagerAdapter(getSupportFragmentManager(), monthsList);
        viewPager.setAdapter(pagerAdapter);

        viewPager.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            }

            @Override
            public void onPageSelected(int position) {
                if (position < monthsList.size()) {
                    spinnerMonths.setSelection(position, false);
                }
            }

            @Override
            public void onPageScrollStateChanged(int state) {
            }
        });
    }

    private void setupFAB() {
        fabAdd.setOnClickListener(v -> showAddOptionsDialog());
    }

    private void setupRemindButton() {
        btnRemind.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RemindActivity.class);
            startActivity(intent);
        });
    }

    private void setupAIButton() {
        btnAIAssistant.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AIActivity.class);
            startActivity(intent);
        });
    }

    /**
     * 请求通知权限和精确闹钟权限
     */
    private void requestRequiredPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION);
            }
        }

        RemindManager manager = RemindManager.getInstance(this);
        if (!manager.hasExactAlarmPermission()) {
            manager.requestExactAlarmPermission();
        }
    }

    /**
     * 显示添加选项：账单 或 提醒
     */
    private void showAddOptionsDialog() {
        String[] options = {"添加账单", "添加提醒"};
        new AlertDialog.Builder(this)
                .setTitle("选择操作")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showAddBillDialog();
                    } else {
                        showAddRemindDialog();
                    }
                })
                .show();
    }

    /**
     * 显示添加账单对话框（仅账单字段，不含提醒）
     */
    private void showAddBillDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("添加账单");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        RadioButton rbExpense = dialogView.findViewById(R.id.rbExpense);
        EditText etDate = dialogView.findViewById(R.id.etDate);
        EditText etNote = dialogView.findViewById(R.id.etNote);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        etDate.setText(sdf.format(new Date()));

        builder.setPositiveButton("确定", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String note = etNote.getText().toString().trim();
            String type = rbExpense.isChecked() ? "支出" : "收入";

            if (title.isEmpty()) {
                Toast.makeText(this, "请输入标题", Toast.LENGTH_SHORT).show();
                return;
            }
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "请输入金额", Toast.LENGTH_SHORT).show();
                return;
            }
            if (date.isEmpty()) {
                Toast.makeText(this, "请输入日期", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                BillRecord bill = new BillRecord(title, amount, type, date, note);
                dbHelper.addBill(bill);
                Toast.makeText(this, "账单添加成功", Toast.LENGTH_SHORT).show();
                refreshData();
            } catch (NumberFormatException e) {
                Toast.makeText(this, "金额格式错误", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("取消", null);
        builder.create().show();
    }

    /**
     * 显示添加提醒对话框（独立提醒事务）
     */
    private void showAddRemindDialog() {
        RemindHelper.showAddRemindDialog(this, dbHelper, null);
    }

    /**
     * 初始化所有未完成的提醒任务
     */
    private void initReminders() {
        List<RemindRecord> reminds = dbHelper.getPendingReminds();
        RemindManager manager = RemindManager.getInstance(this);

        for (RemindRecord remind : reminds) {
            if (remind.getRemindTime() > System.currentTimeMillis()) {
                manager.scheduleRemind(
                        remind.getId(),
                        remind.getRemindTime(),
                        remind.getTitle(),
                        remind.getContent()
                );
            } else {
                dbHelper.completeRemind(remind.getId());
            }
        }
    }

    public void refreshData() {
        monthsList.clear();
        List<String> dbMonths = dbHelper.getAllMonths();

        if (dbMonths.isEmpty()) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
            monthsList.add(sdf.format(new Date()));
        } else {
            monthsList.addAll(dbMonths);
        }

        monthSpinnerAdapter.notifyDataSetChanged();
        pagerAdapter.updateMonths(monthsList);
        viewPager.setAdapter(pagerAdapter);

        if (spinnerMonths.getSelectedItemPosition() >= 0) {
            viewPager.setCurrentItem(spinnerMonths.getSelectedItemPosition());
        }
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
        refreshData();
        initReminders();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_ai_assistant) {
            Intent intent = new Intent(this, AIActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

package com.example.accounting;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 月份账单Fragment：显示指定月份的账单列表
 */
public class MonthBillFragment extends Fragment {
    private String month;
    private ListView lvBills;
    private SwipeRefreshLayout swipeRefresh;
    private BillAdapter adapter;
    private List<BillGroup> billGroups;
    private BillDatabaseHelper dbHelper;

    private TextView tvTotalIncome;
    private TextView tvTotalExpense;
    private TextView tvBalance;

    public MonthBillFragment() {
    }

    public static MonthBillFragment newInstance(String month) {
        MonthBillFragment fragment = new MonthBillFragment();
        Bundle args = new Bundle();
        args.putString("month", month);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            month = getArguments().getString("month");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_month_bill, container, false);

        dbHelper = new BillDatabaseHelper(getContext());

        initViews(view);
        setupSwipeRefresh();
        loadBills();

        return view;
    }

    private void initViews(View view) {
        lvBills = view.findViewById(R.id.lvBills);
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        tvTotalIncome = view.findViewById(R.id.tvTotalIncome);
        tvTotalExpense = view.findViewById(R.id.tvTotalExpense);
        tvBalance = view.findViewById(R.id.tvBalance);
    }

    private void setupSwipeRefresh() {
        swipeRefresh.setOnRefreshListener(() -> {
            loadBills();
            swipeRefresh.setRefreshing(false);
        });

        swipeRefresh.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light);
    }

    private void loadBills() {
        List<BillRecord> bills = dbHelper.getBillsByMonth(month);
        billGroups = groupBillsByDate(bills);

        if (adapter == null) {
            adapter = new BillAdapter(getContext(), billGroups, new BillAdapter.OnBillActionListener() {
                @Override
                public void onDelete(BillRecord bill) {
                    showDeleteConfirmDialog(bill);
                }

                @Override
                public void onEdit(BillRecord bill) {
                    showEditBillDialog(bill);
                }
            });
            lvBills.setAdapter(adapter);
            setupEmptyView();
        } else {
            adapter.updateData(billGroups);
        }

        updateStatistics();
    }

    private List<BillGroup> groupBillsByDate(List<BillRecord> bills) {
        List<BillGroup> groups = new ArrayList<>();

        if (bills == null || bills.isEmpty()) {
            return groups;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        String today = sdf.format(new Date());

        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        String yesterday = sdf.format(calendar.getTime());

        for (BillRecord bill : bills) {
            String billDate = bill.getDate();
            BillGroup existingGroup = null;

            for (BillGroup group : groups) {
                if (group.getDate().equals(billDate)) {
                    existingGroup = group;
                    break;
                }
            }

            if (existingGroup == null) {
                String dateLabel;
                if (billDate.equals(today)) {
                    dateLabel = "今天";
                } else if (billDate.equals(yesterday)) {
                    dateLabel = "昨天";
                } else {
                    dateLabel = billDate;
                }

                existingGroup = new BillGroup(billDate, dateLabel);
                groups.add(existingGroup);
            }

            existingGroup.addBill(bill);
        }

        return groups;
    }

    private void setupEmptyView() {
        if (billGroups.isEmpty()) {
            TextView emptyView = new TextView(getContext());
            emptyView.setText("暂无账单，点击 + 添加");
            emptyView.setGravity(android.view.Gravity.CENTER);
            emptyView.setTextSize(16);
            emptyView.setTextColor(0xFF999999);
            emptyView.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                    android.widget.AbsListView.LayoutParams.MATCH_PARENT,
                    android.widget.AbsListView.LayoutParams.MATCH_PARENT));
            lvBills.setEmptyView(emptyView);
        }
    }

    private void updateStatistics() {
        double totalIncome = dbHelper.getTotalIncome(month);
        double totalExpense = dbHelper.getTotalExpense(month);
        double balance = totalIncome - totalExpense;

        tvTotalIncome.setText(String.format(Locale.getDefault(), "%.2f", totalIncome));
        tvTotalExpense.setText(String.format(Locale.getDefault(), "%.2f", totalExpense));
        tvBalance.setText(String.format(Locale.getDefault(), "%.2f", balance));

        if (balance >= 0) {
            tvBalance.setTextColor(0xFF4CAF50);
        } else {
            tvBalance.setTextColor(0xFFF44336);
        }
    }

    private void showDeleteConfirmDialog(BillRecord bill) {
        new AlertDialog.Builder(getContext())
                .setTitle("确认删除")
                .setMessage("确定要删除这条账单吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    dbHelper.deleteBill(bill.getId());
                    Toast.makeText(getContext(), "已删除", Toast.LENGTH_SHORT).show();
                    loadBills();

                    if (getActivity() instanceof MainActivity) {
                        ((MainActivity) getActivity()).refreshData();
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showEditBillDialog(BillRecord bill) {
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("编辑账单");

        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_bill, null);
        builder.setView(dialogView);

        EditText etTitle = dialogView.findViewById(R.id.etTitle);
        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        RadioGroup rgType = dialogView.findViewById(R.id.rgType);
        RadioButton rbExpense = dialogView.findViewById(R.id.rbExpense);
        RadioButton rbIncome = dialogView.findViewById(R.id.rbIncome);
        EditText etDate = dialogView.findViewById(R.id.etDate);
        EditText etNote = dialogView.findViewById(R.id.etNote);

        etTitle.setText(bill.getTitle());
        etAmount.setText(String.valueOf(bill.getAmount()));
        etDate.setText(bill.getDate());
        etNote.setText(bill.getNote());

        if ("支出".equals(bill.getType())) {
            rbExpense.setChecked(true);
        } else {
            rbIncome.setChecked(true);
        }

        builder.setPositiveButton("保存", (dialog, which) -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String date = etDate.getText().toString().trim();
            String note = etNote.getText().toString().trim();
            String type = rbExpense.isChecked() ? "支出" : "收入";

            if (title.isEmpty()) {
                Toast.makeText(getContext(), "请输入标题", Toast.LENGTH_SHORT).show();
                return;
            }
            if (amountStr.isEmpty()) {
                Toast.makeText(getContext(), "请输入金额", Toast.LENGTH_SHORT).show();
                return;
            }
            if (date.isEmpty()) {
                Toast.makeText(getContext(), "请输入日期", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);

                bill.setTitle(title);
                bill.setAmount(amount);
                bill.setType(type);
                bill.setDate(date);
                bill.setNote(note);

                dbHelper.updateBill(bill);

                Toast.makeText(getContext(), "修改成功", Toast.LENGTH_SHORT).show();
                loadBills();

                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).refreshData();
                }
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "金额格式错误", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("取消", null);
        builder.create().show();
    }

    public void refreshData() {
        if (dbHelper != null) {
            loadBills();
        }
    }
}

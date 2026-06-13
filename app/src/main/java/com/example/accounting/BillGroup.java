package com.example.accounting;

import java.util.ArrayList;
import java.util.List;

/**
 * 按日期分组的账单记录
 * 用于在列表中按日期分组显示账单
 */
public class BillGroup {
    private String date;           // 日期 (yyyy-MM-dd)
    private String dateLabel;      // 日期标签（今天、昨天、更早）
    private List<BillRecord> bills; // 该日期的账单列表
    private double dailyIncome;    // 当天总收入
    private double dailyExpense;   // 当天总支出

    public BillGroup(String date, String dateLabel) {
        this.date = date;
        this.dateLabel = dateLabel;
        this.bills = new ArrayList<>();
        this.dailyIncome = 0;
        this.dailyExpense = 0;
    }

    // 添加账单并计算收支
    public void addBill(BillRecord bill) {
        bills.add(bill);
        if ("收入".equals(bill.getType())) {
            dailyIncome += bill.getAmount();
        } else {
            dailyExpense += bill.getAmount();
        }
    }

    // Getters and Setters
    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getDateLabel() {
        return dateLabel;
    }

    public void setDateLabel(String dateLabel) {
        this.dateLabel = dateLabel;
    }

    public List<BillRecord> getBills() {
        return bills;
    }

    public void setBills(List<BillRecord> bills) {
        this.bills = bills;
    }

    public double getDailyIncome() {
        return dailyIncome;
    }

    public void setDailyIncome(double dailyIncome) {
        this.dailyIncome = dailyIncome;
    }

    public double getDailyExpense() {
        return dailyExpense;
    }

    public void setDailyExpense(double dailyExpense) {
        this.dailyExpense = dailyExpense;
    }

    public int getBillCount() {
        return bills.size();
    }
}

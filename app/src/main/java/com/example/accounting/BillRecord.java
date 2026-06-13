package com.example.accounting;

public class BillRecord {
    private int id;
    private String title;
    private double amount;
    private String type;
    private String date;
    private String month;
    private String note;

    public BillRecord() {
    }

    public BillRecord(String title, double amount, String type, String date, String note) {
        this.title = title;
        this.amount = amount;
        this.type = type;
        this.date = date;
        this.note = note;
        if (date != null && date.length() >= 7) {
            this.month = date.substring(0, 7);
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
        if (date != null && date.length() >= 7) {
            this.month = date.substring(0, 7);
        }
    }

    public String getMonth() {
        return month;
    }

    public void setMonth(String month) {
        this.month = month;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}

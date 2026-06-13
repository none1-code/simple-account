package com.example.accounting;

public class RemindRecord {
    private int id;
    private String title;       // 提醒标题
    private String content;     // 提醒内容
    private long remindTime;    // 提醒时间戳（毫秒）
    private boolean isCompleted; // 是否已完成

    public RemindRecord() {
    }

    public RemindRecord(String title, String content, long remindTime) {
        this.title = title;
        this.content = content;
        this.remindTime = remindTime;
        this.isCompleted = false;
    }

    // Getters and Setters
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

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getRemindTime() {
        return remindTime;
    }

    public void setRemindTime(long remindTime) {
        this.remindTime = remindTime;
    }

    public boolean isCompleted() {
        return isCompleted;
    }

    public void setCompleted(boolean completed) {
        isCompleted = completed;
    }
}

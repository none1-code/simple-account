package com.example.accounting;

/**
 * AI对话消息数据类
 */
public class Message {
    public static final int TYPE_USER = 0;    // 用户消息
    public static final int TYPE_AI = 1;      // AI回复
    public static final int TYPE_LOADING = 2; // 加载状态

    private String content;   // 消息内容
    private int type;         // 消息类型

    public Message(String content, int type) {
        this.content = content;
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }
}

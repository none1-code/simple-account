package com.example.accounting;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * AI助手对话页面
 */
public class AIActivity extends AppCompatActivity {
    private RecyclerView rvMessages;
    private EditText etInput;
    private Button btnSend, btnSummary, btnBudget, btnReminder;
    private MessageAdapter adapter;
    private List<Message> messageList;
    private BillDatabaseHelper dbHelper;

    // DeepSeek API配置（API Key 通过 BuildConfig 从 local.properties 注入，不会泄露到 Git）
    private static final String API_KEY = BuildConfig.DEEPSEEK_API_KEY;
    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai);

        dbHelper = new BillDatabaseHelper(this);
        
        initViews();
        setupRecyclerView();
        setupClickListeners();
        
        // 添加欢迎消息
        addMessage("你好！我是AI记账助手，可以帮你分析账单、添加账单和设置提醒。\n" +
                "例如：「帮我记一笔午餐30元」或「明天早上9点提醒我还款」", Message.TYPE_AI);
    }

    /**
     * 初始化视图
     */
    private void initViews() {
        rvMessages = findViewById(R.id.rvMessages);
        etInput = findViewById(R.id.etInput);
        btnSend = findViewById(R.id.btnSend);
        btnSummary = findViewById(R.id.btnSummary);
        btnBudget = findViewById(R.id.btnBudget);
        btnReminder = findViewById(R.id.btnReminder);
    }

    /**
     * 设置RecyclerView
     */
    private void setupRecyclerView() {
        messageList = new ArrayList<>();
        adapter = new MessageAdapter(messageList);
        rvMessages.setLayoutManager(new LinearLayoutManager(this));
        rvMessages.setAdapter(adapter);
    }

    /**
     * 设置点击事件
     */
    private void setupClickListeners() {
        // 发送按钮
        btnSend.setOnClickListener(v -> sendMessage());

        // 快捷按钮
        btnSummary.setOnClickListener(v -> sendQuickMessage("请总结我本月的支出情况"));
        btnBudget.setOnClickListener(v -> sendQuickMessage("根据我的消费情况，推荐一个合理的预算"));
        btnReminder.setOnClickListener(v -> sendQuickMessage("明天早上9点提醒我检查本月账单"));
    }

    /**
     * 发送快捷消息
     */
    private void sendQuickMessage(String text) {
        etInput.setText(text);
        sendMessage();
    }

    /**
     * 发送消息
     */
    private void sendMessage() {
        String userInput = etInput.getText().toString().trim();
        if (userInput.isEmpty()) {
            Toast.makeText(this, "请输入内容", Toast.LENGTH_SHORT).show();
            return;
        }

        // 添加用户消息
        addMessage(userInput, Message.TYPE_USER);
        etInput.setText("");

        // 显示加载状态
        int loadingPosition = messageList.size();
        addMessage("", Message.TYPE_LOADING);

        // 在子线程调用AI API
        new Thread(() -> {
            try {
                // 获取记账数据
                String billData = getBillDataForAI();
                
                // 构建提示词
                String prompt = buildPrompt(billData, userInput);
                
                // 调用DeepSeek API
                String aiResponse = callDeepSeekAPI(prompt);
                
                // 在主线程更新UI
                runOnUiThread(() -> {
                    // 移除加载消息
                    if (loadingPosition < messageList.size()) {
                        messageList.remove(loadingPosition);
                        adapter.notifyItemRemoved(loadingPosition);
                    }
                    
                    // 处理AI回复（检查是否有添加指令）
                    processAIResponse(aiResponse);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    // 移除加载消息
                    if (loadingPosition < messageList.size()) {
                        messageList.remove(loadingPosition);
                        adapter.notifyItemRemoved(loadingPosition);
                    }
                    
                    // 显示错误信息
                    addMessage("抱歉，出错了：" + e.getMessage(), Message.TYPE_AI);
                });
            }
        }).start();
    }

    /**
     * 添加消息到列表
     */
    private void addMessage(String content, int type) {
        messageList.add(new Message(content, type));
        adapter.notifyItemInserted(messageList.size() - 1);
        rvMessages.scrollToPosition(messageList.size() - 1);
    }

    /**
     * 获取账单数据用于AI分析
     */
    private String getBillDataForAI() {
        StringBuilder sb = new StringBuilder();
        
        // 获取当前月份
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM", Locale.getDefault());
        String currentMonth = sdf.format(new Date());
        
        // 获取本月账单
        List<BillRecord> bills = dbHelper.getBillsByMonth(currentMonth);
        
        // 计算本月总收支
        double totalIncome = dbHelper.getTotalIncome(currentMonth);
        double totalExpense = dbHelper.getTotalExpense(currentMonth);
        
        sb.append("【本月统计】\n");
        sb.append(String.format("总收入：%.2f元\n", totalIncome));
        sb.append(String.format("总支出：%.2f元\n", totalExpense));
        sb.append(String.format("结余：%.2f元\n\n", totalIncome - totalExpense));
        
        // 获取最近7天的账单
        sb.append("【最近7天账单】\n");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, -7);
        String sevenDaysAgo = sdf.format(calendar.getTime());
        
        int count = 0;
        for (BillRecord bill : bills) {
            if (bill.getDate().compareTo(sevenDaysAgo) >= 0 && count < 20) {
                sb.append(String.format("%s %s %.2f元 %s", 
                        bill.getDate(),
                        bill.getType(),
                        bill.getAmount(),
                        bill.getTitle()));
                if (bill.getNote() != null && !bill.getNote().isEmpty()) {
                    sb.append(" (").append(bill.getNote()).append(")");
                }
                sb.append("\n");
                count++;
            }
        }
        
        if (count == 0) {
            sb.append("暂无最近7天的账单记录\n");
        }
        
        return sb.toString();
    }

    /**
     * 构建提示词
     */
    private String buildPrompt(String billData, String userQuestion) {
        SimpleDateFormat dateFmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat timeFmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        String today = dateFmt.format(new Date());

        return String.format(
            "你是一个专业的记账助手。以下是用户的记账数据：\n\n%s\n" +
            "用户问题：%s\n\n" +
            "请用简洁友好的语气回答。\n\n" +
            "【重要规则】当用户要求添加账单或设置提醒时，你必须在回复的最后一行单独输出一条指令（不要有其他文字在同一行）：\n" +
            "添加账单：ADD_BILL|标题|金额|类型|日期|备注\n" +
            "添加提醒：ADD_REMIND|标题|内容|时间\n" +
            "类型只能是「收入」或「支出」。日期格式 yyyy-MM-dd，时间格式 yyyy-MM-dd HH:mm。\n" +
            "今天日期是 %s。如果用户未指定日期，默认使用今天。\n" +
            "示例回复：\n" +
            "好的，已帮你记录这笔支出~\n" +
            "ADD_BILL|午餐|30|支出|%s|公司附近餐厅",
            billData,
            userQuestion,
            today,
            today
        );
    }

    /**
     * 调用DeepSeek API
     */
    private String callDeepSeekAPI(String prompt) throws Exception {
        URL url = new URL(API_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);
        
        // 构建请求体
        JSONObject jsonBody = new JSONObject();
        jsonBody.put("model", "deepseek-chat");
        
        JSONArray messages = new JSONArray();
        JSONObject message = new JSONObject();
        message.put("role", "user");
        message.put("content", prompt);
        messages.put(message);
        
        jsonBody.put("messages", messages);
        
        // 发送请求
        OutputStream os = conn.getOutputStream();
        os.write(jsonBody.toString().getBytes("UTF-8"));
        os.flush();
        os.close();
        
        // 读取响应
        int responseCode = conn.getResponseCode();
        
        // 读取响应内容（包括错误信息）
        BufferedReader errorReader = new BufferedReader(new InputStreamReader(
            responseCode == HttpURLConnection.HTTP_OK ? conn.getInputStream() : conn.getErrorStream()
        ));
        StringBuilder errorResponse = new StringBuilder();
        String errorLine;
        while ((errorLine = errorReader.readLine()) != null) {
            errorResponse.append(errorLine);
        }
        errorReader.close();
        
        if (responseCode == HttpURLConnection.HTTP_OK) {
            // 解析JSON响应
            JSONObject jsonResponse = new JSONObject(errorResponse.toString());
            JSONArray choices = jsonResponse.getJSONArray("choices");
            if (choices.length() > 0) {
                JSONObject firstChoice = choices.getJSONObject(0);
                JSONObject msg = firstChoice.getJSONObject("message");
                return msg.getString("content");
            }
        } else {
            // 根据状态码提供更详细的错误信息
            String errorMsg = parseErrorMessage(responseCode, errorResponse.toString());
            throw new Exception(errorMsg);
        }
        
        return "抱歉，我没有理解你的问题。";
    }
    
    /**
     * 处理AI回复：从自然语言中提取并执行 ADD_BILL / ADD_REMIND 指令
     */
    private void processAIResponse(String response) {
        String billCommand = extractCommand(response, "ADD_BILL");
        String remindCommand = extractCommand(response, "ADD_REMIND");

        // 显示去掉指令行后的友好回复
        String displayText = removeCommandsFromResponse(response);
        if (!displayText.isEmpty()) {
            addMessage(displayText, Message.TYPE_AI);
        }

        if (billCommand != null) {
            handleAddBillCommand(billCommand);
        } else if (remindCommand != null) {
            handleAddRemindCommand(remindCommand);
        } else if (displayText.isEmpty()) {
            addMessage(response, Message.TYPE_AI);
        }
    }

    /**
     * 从 AI 回复中提取指令行（支持指令嵌入在自然语言或代码块中）
     */
    private String extractCommand(String response, String prefix) {
        Pattern pattern = Pattern.compile(prefix + "\\|[^\\n\\r]+");
        Matcher matcher = pattern.matcher(response);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return null;
    }

    /**
     * 移除回复中的指令行，保留友好文字
     */
    private String removeCommandsFromResponse(String response) {
        String cleaned = response
                .replaceAll("ADD_BILL\\|[^\\n\\r]+", "")
                .replaceAll("ADD_REMIND\\|[^\\n\\r]+", "")
                .trim();
        return cleaned;
    }

    /**
     * 处理添加账单指令
     */
    private void handleAddBillCommand(String command) {
        String[] parts = command.split("\\|", -1);
        if (parts.length >= 5) {
            String title = parts[1].trim();
            String amountStr = parts[2].trim().replaceAll("[^0-9.]", "");
            String type = parts[3].trim();
            String date = parts[4].trim();
            String note = parts.length > 5 ? parts[5].trim() : "";

            if (!"收入".equals(type) && !"支出".equals(type)) {
                type = "支出";
            }

            try {
                double amount = Double.parseDouble(amountStr);
                BillRecord bill = new BillRecord(title, amount, type, date, note);
                dbHelper.addBill(bill);

                addMessage("✓ 已成功添加账单：" + title + " " + amount + "元（" + type + "）", Message.TYPE_AI);
                Toast.makeText(this, "账单添加成功", Toast.LENGTH_SHORT).show();
            } catch (NumberFormatException e) {
                addMessage("抱歉，金额格式不正确，无法添加账单。", Message.TYPE_AI);
            }
        } else {
            addMessage("抱歉，添加账单的指令格式不正确。", Message.TYPE_AI);
        }
    }

    /**
     * 处理添加提醒指令
     */
    private void handleAddRemindCommand(String command) {
        String[] parts = command.split("\\|", -1);
        if (parts.length >= 4) {
            String title = parts[1].trim();
            String content = parts[2].trim();
            String timeStr = parts[3].trim();

            try {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
                Date remindDate = sdf.parse(timeStr);

                if (remindDate != null && remindDate.getTime() > System.currentTimeMillis()) {
                    RemindRecord remind = new RemindRecord(title, content, remindDate.getTime());
                    long id = dbHelper.addRemind(remind);

                    RemindManager.getInstance(this).scheduleRemind(
                            (int) id,
                            remindDate.getTime(),
                            title,
                            content
                    );

                    addMessage("✓ 已成功设置提醒：" + title + "，时间 " + timeStr, Message.TYPE_AI);
                    Toast.makeText(this, "提醒设置成功", Toast.LENGTH_SHORT).show();
                } else {
                    addMessage("抱歉，提醒时间不能早于当前时间。", Message.TYPE_AI);
                }
            } catch (Exception e) {
                addMessage("抱歉，时间格式不正确，请使用 yyyy-MM-dd HH:mm 格式。", Message.TYPE_AI);
            }
        } else {
            addMessage("抱歉，添加提醒的指令格式不正确。", Message.TYPE_AI);
        }
    }

    /**
     * 解析错误信息
     */
    private String parseErrorMessage(int code, String responseBody) {
        switch (code) {
            case 401:
                return "API Key 无效或已过期，请检查配置";
            case 402:
                return "账户余额不足，请到 DeepSeek 官网充值";
            case 403:
                return "没有权限访问该 API";
            case 404:
                return "API 地址错误";
            case 429:
                return "请求过于频繁，请稍后再试";
            case 500:
                return "服务器内部错误";
            case 503:
                return "服务暂时不可用";
            default:
                try {
                    JSONObject errorJson = new JSONObject(responseBody);
                    if (errorJson.has("error")) {
                        JSONObject error = errorJson.getJSONObject("error");
                        return error.optString("message", "未知错误");
                    }
                } catch (Exception e) {
                    // 忽略解析错误
                }
                return "API请求失败，状态码：" + code;
        }
    }
}

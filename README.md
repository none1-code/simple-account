# 简单记账本（Simple Accounting Book）

一款基于 Android 的个人记账应用，支持手动记账、定时提醒和 AI 智能辅助记账。

## 功能概览

- **账单管理** — 添加/编辑/删除账单，按月分组浏览，月度收支统计
- **提醒事务** — 定时提醒，实时倒计时，后台系统通知 + 前台弹窗
- **AI 智能助手** — 接入 DeepSeek 大模型，支持自然语言记账和消费分析

## 技术栈

| 类别 | 技术 |
|------|------|
| 语言 | Java 11 |
| 最低 SDK | Android 12 (API 31) |
| 目标 SDK | Android 16 (API 36) |
| 数据库 | SQLite (SQLiteOpenHelper) |
| UI | Material Design 3, ViewPager, RecyclerView |
| AI | DeepSeek API (deepseek-chat) |
| 提醒 | AlarmManager + BroadcastReceiver |

## 快速开始

### 1. 克隆项目

```bash
git clone <your-repo-url>
cd simple-accounting-book
```

### 2. 配置 DeepSeek API Key

AI 助手功能需要 DeepSeek API Key。

**获取 API Key：**
1. 访问 [DeepSeek 开放平台](https://platform.deepseek.com/) 注册账号
2. 进入 API Keys 页面，创建一个新的 API Key
3. 复制你的 API Key

**配置到项目：**
在项目根目录的 `local.properties` 文件中添加一行：

```properties
DEEPSEEK_API_KEY=你的DeepSeek_API_Key
```

> ⚠️ `local.properties` 已在 `.gitignore` 中，不会被提交到 Git，确保你的 API Key 不会泄露。

### 3. 构建运行

用 Android Studio 打开项目，Sync Gradle，然后点击 Run。

## 项目结构

```
app/src/main/java/com/example/accounting/
├── MainActivity.java          # 主页面（账单列表 + 月份切换）
├── MonthBillFragment.java     # 单月账单 Fragment
├── MonthPagerAdapter.java     # ViewPager 适配器
├── BillRecord.java            # 账单数据模型
├── BillGroup.java             # 日期分组模型
├── BillAdapter.java           # 账单列表适配器
├── BillDatabaseHelper.java    # SQLite 数据库帮助类
├── RemindRecord.java          # 提醒数据模型
├── RemindManager.java         # 闹钟管理器（单例）
├── RemindReceiver.java        # 闹钟广播接收器
├── RemindHelper.java          # 提醒对话框工具
├── RemindActivity.java        # 提醒列表页面
├── RemindAdapter.java         # 提醒列表适配器
├── RemindEventBus.java        # 提醒事件总线（前台弹窗）
├── AIActivity.java            # AI 对话页面
├── Message.java               # 聊天消息模型
└── MessageAdapter.java        # 聊天消息适配器
```

## 文档

- [需求分析文档](需求分析文档.md)
- [系统设计文档](系统设计文档.md)

## 开源协议

MIT License

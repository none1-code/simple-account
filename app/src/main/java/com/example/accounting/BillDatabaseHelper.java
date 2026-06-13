package com.example.accounting;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class BillDatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "accounting.db";
    private static final int DATABASE_VERSION = 3; // 升级到版本3，分离提醒事务
    
    // 表名和列名
    private static final String TABLE_BILLS = "bills";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_AMOUNT = "amount";
    private static final String COLUMN_TYPE = "type";
    private static final String COLUMN_DATE = "date";
    private static final String COLUMN_MONTH = "month";
    private static final String COLUMN_NOTE = "note";
    
    private static final String TABLE_REMINDS = "reminds";
    private static final String COLUMN_REMIND_CONTENT = "content";
    private static final String COLUMN_REMIND_TIME = "time";
    private static final String COLUMN_REMIND_COMPLETED = "completed";

    public BillDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createBillsTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_AMOUNT + " REAL, " +
                COLUMN_TYPE + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_MONTH + " TEXT, " +
                COLUMN_NOTE + " TEXT)";
        db.execSQL(createBillsTable);

        String createRemindsTable = "CREATE TABLE " + TABLE_REMINDS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_TITLE + " TEXT, " +
                COLUMN_REMIND_CONTENT + " TEXT, " +
                COLUMN_REMIND_TIME + " INTEGER, " +
                COLUMN_REMIND_COMPLETED + " INTEGER DEFAULT 0)";
        db.execSQL(createRemindsTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_BILLS + " ADD COLUMN " + COLUMN_REMIND_TIME + " INTEGER DEFAULT -1");
        }
        if (oldVersion < 3) {
            // 创建提醒表
            String createRemindsTable = "CREATE TABLE " + TABLE_REMINDS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TITLE + " TEXT, " +
                    COLUMN_REMIND_CONTENT + " TEXT, " +
                    COLUMN_REMIND_TIME + " INTEGER, " +
                    COLUMN_REMIND_COMPLETED + " INTEGER DEFAULT 0)";
            db.execSQL(createRemindsTable);
        }
    }

    // 添加账单记录
    public long addBill(BillRecord bill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, bill.getTitle());
        values.put(COLUMN_AMOUNT, bill.getAmount());
        values.put(COLUMN_TYPE, bill.getType());
        values.put(COLUMN_DATE, bill.getDate());
        values.put(COLUMN_MONTH, bill.getMonth());
        values.put(COLUMN_NOTE, bill.getNote());
        
        long id = db.insert(TABLE_BILLS, null, values);
        db.close();
        return id;
    }

    // 添加提醒记录
    public long addRemind(RemindRecord remind) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, remind.getTitle());
        values.put(COLUMN_REMIND_CONTENT, remind.getContent());
        values.put(COLUMN_REMIND_TIME, remind.getRemindTime());
        values.put(COLUMN_REMIND_COMPLETED, remind.isCompleted() ? 1 : 0);
        
        long id = db.insert(TABLE_REMINDS, null, values);
        db.close();
        return id;
    }

    // 获取所有未完成的提醒
    public List<RemindRecord> getPendingReminds() {
        List<RemindRecord> reminds = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_REMINDS, null, COLUMN_REMIND_COMPLETED + "=?", 
                new String[]{"0"}, null, null, COLUMN_REMIND_TIME + " ASC");
        
        if (cursor.moveToFirst()) {
            do {
                RemindRecord remind = new RemindRecord();
                remind.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                remind.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                remind.setContent(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_REMIND_CONTENT)));
                remind.setRemindTime(cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_REMIND_TIME)));
                remind.setCompleted(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_REMIND_COMPLETED)) == 1);
                reminds.add(remind);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return reminds;
    }

    // 删除提醒
    public void deleteRemind(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_REMINDS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 标记提醒为已完成
    public void completeRemind(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_REMIND_COMPLETED, 1);
        db.update(TABLE_REMINDS, values, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 获取指定月份的所有账单
    public List<BillRecord> getBillsByMonth(String month) {
        List<BillRecord> bills = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(TABLE_BILLS, null, COLUMN_MONTH + "=?", 
                new String[]{month}, null, null, COLUMN_DATE + " DESC");
        
        if (cursor.moveToFirst()) {
            do {
                BillRecord bill = new BillRecord();
                bill.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                bill.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)));
                bill.setAmount(cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_AMOUNT)));
                bill.setType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)));
                bill.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                bill.setMonth(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MONTH)));
                bill.setNote(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE)));
                bills.add(bill);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return bills;
    }

    // 获取所有有账单的月份列表
    public List<String> getAllMonths() {
        List<String> months = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        
        Cursor cursor = db.query(true, TABLE_BILLS, new String[]{COLUMN_MONTH}, 
                null, null, null, null, COLUMN_MONTH + " DESC", null);
        
        if (cursor.moveToFirst()) {
            do {
                String month = cursor.getString(0);
                if (!months.contains(month)) {
                    months.add(month);
                }
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return months;
    }

    // 删除账单
    public void deleteBill(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BILLS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // 更新账单记录
    public void updateBill(BillRecord bill) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, bill.getTitle());
        values.put(COLUMN_AMOUNT, bill.getAmount());
        values.put(COLUMN_TYPE, bill.getType());
        values.put(COLUMN_DATE, bill.getDate());
        values.put(COLUMN_MONTH, bill.getMonth());
        values.put(COLUMN_NOTE, bill.getNote());
        
        db.update(TABLE_BILLS, values, COLUMN_ID + "=?", 
                new String[]{String.valueOf(bill.getId())});
        db.close();
    }

    // 获取指定月份的总收入
    public double getTotalIncome(String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_BILLS + 
            " WHERE " + COLUMN_MONTH + "=? AND " + COLUMN_TYPE + "=?",
            new String[]{month, "收入"}
        );
        
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // 获取指定月份的总支出
    public double getTotalExpense(String month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
            "SELECT SUM(" + COLUMN_AMOUNT + ") FROM " + TABLE_BILLS + 
            " WHERE " + COLUMN_MONTH + "=? AND " + COLUMN_TYPE + "=?",
            new String[]{month, "支出"}
        );
        
        double total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        db.close();
        return total;
    }
}

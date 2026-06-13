package com.example.accounting;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * 账单适配器：支持按日期分组显示，点击删除按钮删除
 */
public class BillAdapter extends BaseAdapter {
    private Context context;
    private List<BillGroup> billGroups; // 按日期分组的账单列表
    private OnBillActionListener listener; // 操作监听器

    // 视图类型常量
    private static final int TYPE_HEADER = 0; // 日期分组头部
    private static final int TYPE_BILL = 1;   // 账单项

    /**
     * 账单操作监听器接口
     */
    public interface OnBillActionListener {
        void onDelete(BillRecord bill); // 删除账单
        void onEdit(BillRecord bill);   // 编辑账单
    }

    public BillAdapter(Context context, List<BillGroup> billGroups, OnBillActionListener listener) {
        this.context = context;
        this.billGroups = billGroups;
        this.listener = listener;
    }

    @Override
    public int getCount() {
        // 计算总项数（每个分组头部 + 该分组下的所有账单）
        int count = 0;
        for (BillGroup group : billGroups) {
            count += 1 + group.getBillCount(); // 1个头部 + N个账单
        }
        return count;
    }

    @Override
    public Object getItem(int position) {
        // 返回指定位置的项（可能是头部或账单）
        int currentPos = 0;
        for (BillGroup group : billGroups) {
            if (position == currentPos) {
                return group; // 返回分组头部
            }
            currentPos++;
            if (position < currentPos + group.getBillCount()) {
                return group.getBills().get(position - currentPos); // 返回账单
            }
            currentPos += group.getBillCount();
        }
        return null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public int getViewTypeCount() {
        return 2; // 两种视图类型：头部和账单
    }

    @Override
    public int getItemViewType(int position) {
        int currentPos = 0;
        for (BillGroup group : billGroups) {
            if (position == currentPos) {
                return TYPE_HEADER; // 头部视图
            }
            currentPos++;
            if (position < currentPos + group.getBillCount()) {
                return TYPE_BILL; // 账单视图
            }
            currentPos += group.getBillCount();
        }
        return TYPE_BILL;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        int viewType = getItemViewType(position);

        if (viewType == TYPE_HEADER) {
            // 渲染日期分组头部
            return renderHeader(position, convertView, parent);
        } else {
            // 渲染账单项
            return renderBillItem(position, convertView, parent);
        }
    }

    /**
     * 渲染日期分组头部
     */
    private View renderHeader(int position, View convertView, ViewGroup parent) {
        HeaderViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_bill_group_header, parent, false);
            holder = new HeaderViewHolder();
            holder.tvDateLabel = convertView.findViewById(R.id.tvDateLabel);
            holder.tvDateSummary = convertView.findViewById(R.id.tvDateSummary);
            convertView.setTag(holder);
        } else {
            holder = (HeaderViewHolder) convertView.getTag();
        }

        BillGroup group = (BillGroup) getItem(position);
        if (group != null) {
            holder.tvDateLabel.setText(group.getDateLabel());
            // 显示当日收支统计
            String summary = String.format("收入 %.2f | 支出 %.2f",
                    group.getDailyIncome(), group.getDailyExpense());
            holder.tvDateSummary.setText(summary);
        }

        return convertView;
    }

    /**
     * 渲染账单项
     */
    private View renderBillItem(int position, View convertView, ViewGroup parent) {
        BillViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_bill, parent, false);
            holder = new BillViewHolder();
            holder.cardBill = convertView.findViewById(R.id.cardBill);
            holder.btnDelete = convertView.findViewById(R.id.btnDelete);
            holder.tvTitle = convertView.findViewById(R.id.tvTitle);
            holder.tvDate = convertView.findViewById(R.id.tvDate);
            holder.tvNote = convertView.findViewById(R.id.tvNote);
            holder.tvType = convertView.findViewById(R.id.tvType);
            holder.tvAmount = convertView.findViewById(R.id.tvAmount);
            holder.btnDelete = convertView.findViewById(R.id.btnDelete);
            convertView.setTag(holder);
        } else {
            holder = (BillViewHolder) convertView.getTag();
        }

        // 找到对应的账单记录
        BillRecord bill = findBillByPosition(position);
        if (bill != null) {
            holder.tvTitle.setText(bill.getTitle());
            holder.tvDate.setText(bill.getDate());

            // 显示备注（如果有）
            if (bill.getNote() != null && !bill.getNote().isEmpty()) {
                holder.tvNote.setText(bill.getNote());
                holder.tvNote.setVisibility(View.VISIBLE);
            } else {
                holder.tvNote.setVisibility(View.GONE);
            }

            holder.tvType.setText(bill.getType());

            // 根据类型设置颜色和符号
            if ("支出".equals(bill.getType())) {
                holder.tvAmount.setTextColor(0xFFF44336); // 红色
                holder.tvAmount.setText("-" + String.format("%.2f", bill.getAmount()));
            } else {
                holder.tvAmount.setTextColor(0xFF4CAF50); // 绿色
                holder.tvAmount.setText("+" + String.format("%.2f", bill.getAmount()));
            }

            // 设置删除按钮点击事件
            holder.btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(bill);
                }
            });
            
            // 设置长按编辑事件
            holder.cardBill.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onEdit(bill);
                }
                return true;
            });
        }

        return convertView;
    }

    /**
     * 根据位置查找账单记录
     */
    private BillRecord findBillByPosition(int position) {
        int currentPos = 0;
        for (BillGroup group : billGroups) {
            currentPos++; // 跳过头部
            if (position < currentPos + group.getBillCount()) {
                return group.getBills().get(position - currentPos);
            }
            currentPos += group.getBillCount();
        }
        return null;
    }

    /**
     * 更新数据并刷新列表
     */
    public void updateData(List<BillGroup> newBillGroups) {
        this.billGroups = newBillGroups != null ? newBillGroups : new ArrayList<>();
        notifyDataSetChanged();
    }

    // ViewHolder for header
    static class HeaderViewHolder {
        TextView tvDateLabel;
        TextView tvDateSummary;
    }

    // ViewHolder for bill item
    static class BillViewHolder {
        View cardBill;
        ImageButton btnDelete; // 改为 ImageButton
        TextView tvTitle;
        TextView tvDate;
        TextView tvNote;
        TextView tvType;
        TextView tvAmount;
    }
}

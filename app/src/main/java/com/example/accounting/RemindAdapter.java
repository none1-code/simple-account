package com.example.accounting;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * 提醒事务列表适配器，支持倒计时显示
 */
public class RemindAdapter extends RecyclerView.Adapter<RemindAdapter.RemindViewHolder> {
    private List<RemindRecord> reminds;
    private OnRemindActionListener listener;

    public interface OnRemindActionListener {
        void onDelete(RemindRecord remind);
    }

    public RemindAdapter(List<RemindRecord> reminds, OnRemindActionListener listener) {
        this.reminds = reminds != null ? reminds : new ArrayList<>();
        this.listener = listener;
    }

    @NonNull
    @Override
    public RemindViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_remind, parent, false);
        return new RemindViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RemindViewHolder holder, int position) {
        RemindRecord remind = reminds.get(position);

        holder.tvTitle.setText(remind.getTitle());
        holder.tvContent.setText(remind.getContent());
        holder.tvRemindTime.setText("提醒时间：" + RemindHelper.formatRemindTime(remind.getRemindTime()));
        holder.tvCountdown.setText(RemindHelper.formatCountdown(remind.getRemindTime()));

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(remind);
            }
        });
    }

    @Override
    public int getItemCount() {
        return reminds.size();
    }

    public void updateData(List<RemindRecord> newReminds) {
        this.reminds = newReminds != null ? newReminds : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * 刷新所有项的倒计时显示
     */
    public void refreshCountdowns() {
        notifyDataSetChanged();
    }

    static class RemindViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvContent;
        TextView tvRemindTime;
        TextView tvCountdown;
        ImageButton btnDelete;

        RemindViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvRemindTitle);
            tvContent = itemView.findViewById(R.id.tvRemindContent);
            tvRemindTime = itemView.findViewById(R.id.tvRemindTime);
            tvCountdown = itemView.findViewById(R.id.tvCountdown);
            btnDelete = itemView.findViewById(R.id.btnDeleteRemind);
        }
    }
}

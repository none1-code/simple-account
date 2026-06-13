package com.example.accounting;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * AI对话消息适配器
 */
public class MessageAdapter extends RecyclerView.Adapter<MessageAdapter.MessageViewHolder> {
    private List<Message> messages;

    public MessageAdapter(List<Message> messages) {
        this.messages = messages;
    }

    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_message, parent, false);
        return new MessageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = messages.get(position);
        
        // 隐藏所有视图
        holder.tvUserMessage.setVisibility(View.GONE);
        holder.tvAiMessage.setVisibility(View.GONE);
        holder.tvLoading.setVisibility(View.GONE);
        
        // 根据消息类型显示对应视图
        switch (message.getType()) {
            case Message.TYPE_USER:
                holder.tvUserMessage.setText(message.getContent());
                holder.tvUserMessage.setVisibility(View.VISIBLE);
                break;
            case Message.TYPE_AI:
                holder.tvAiMessage.setText(message.getContent());
                holder.tvAiMessage.setVisibility(View.VISIBLE);
                break;
            case Message.TYPE_LOADING:
                holder.tvLoading.setVisibility(View.VISIBLE);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class MessageViewHolder extends RecyclerView.ViewHolder {
        TextView tvUserMessage;
        TextView tvAiMessage;
        TextView tvLoading;

        public MessageViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserMessage = itemView.findViewById(R.id.tvUserMessage);
            tvAiMessage = itemView.findViewById(R.id.tvAiMessage);
            tvLoading = itemView.findViewById(R.id.tvLoading);
        }
    }
}

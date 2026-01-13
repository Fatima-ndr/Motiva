package com.motiva.ui;

import android.text.format.DateUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.motivapp.Helpers.NotificationItem;
import com.example.motivapp.R;

import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.ViewHolder> {

    private List<NotificationItem> notifications;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(NotificationItem item);
    }

    public NotificationAdapter(List<NotificationItem> notifications, OnItemClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_notification, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NotificationItem item = notifications.get(position);
        holder.bind(item, listener);
    }

    @Override
    public int getItemCount() {
        return notifications.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvMessage, tvTime, tvIcon;
        ImageView ivUnreadDot;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvIcon = itemView.findViewById(R.id.tv_icon);
            ivUnreadDot = itemView.findViewById(R.id.iv_unread_dot);
        }

        public void bind(final NotificationItem item, final OnItemClickListener listener) {
            tvTitle.setText(item.getTitle());
            tvMessage.setText(item.getMessage());
            
            CharSequence timeAgo = DateUtils.getRelativeTimeSpanString(
                item.getTimestamp(),
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS
            );
            tvTime.setText(timeAgo);

            // Set Icon based on type
            String iconEmoji = "🔔";
            if (item.getType() != null) {
                switch (item.getType()) {
                    case "REMINDER": iconEmoji = "⏰"; break;
                    case "ACHIEVEMENT": iconEmoji = "🏆"; break;
                    case "SYSTEM": iconEmoji = "⚙️"; break;
                    case "UPDATE": iconEmoji = "🚀"; break;
                }
            }
            tvIcon.setText(iconEmoji);

            if (!item.isRead()) {
                ivUnreadDot.setVisibility(View.VISIBLE);
                tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);
            } else {
                ivUnreadDot.setVisibility(View.GONE);
                tvTitle.setTypeface(null, android.graphics.Typeface.NORMAL);
            }

            itemView.setOnClickListener(v -> listener.onItemClick(item));
        }
    }
}

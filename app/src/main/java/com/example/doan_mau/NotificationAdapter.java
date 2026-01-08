package com.example.doan_mau;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotiViewHolder> {

    private List<NotificationModel> notifications;

    public NotificationAdapter(List<NotificationModel> notifications) {
        this.notifications = notifications;
    }

    @NonNull
    @Override
    public NotiViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotiViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NotiViewHolder holder, int position) {
        NotificationModel noti = notifications.get(position);
        
        String senderName = noti.getSenderName();
        String content = noti.getContent();
        
        // Định dạng tiêu đề và icon dựa trên loại thông báo
        switch (noti.getType()) {
            case "approve":
                holder.tvTitle.setText("Trạng thái bài viết");
                holder.imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
                holder.imgIcon.setColorFilter(Color.parseColor("#10B981")); // Xanh lá
                break;
            case "interaction":
                holder.tvTitle.setText("Tương tác mới");
                holder.imgIcon.setImageResource(android.R.drawable.ic_menu_myplaces);
                holder.imgIcon.setColorFilter(Color.parseColor("#3B82F6")); // Xanh dương
                content = senderName + " " + content;
                break;
            case "report":
                holder.tvTitle.setText("CẢNH BÁO BÁO CÁO");
                holder.imgIcon.setImageResource(android.R.drawable.ic_dialog_alert);
                holder.imgIcon.setColorFilter(Color.parseColor("#EF4444")); // Đỏ
                content = "Người dùng " + senderName + " " + content;
                break;
            default:
                holder.tvTitle.setText("Thông báo");
                holder.imgIcon.setImageResource(android.R.drawable.ic_dialog_info);
        }

        holder.tvContent.setText(content);
        holder.tvTime.setText(noti.getCreatedAt().substring(0, 10)); // Lấy ngày YYYY-MM-DD
        
        if (!noti.isRead()) {
            holder.itemView.setBackgroundColor(Color.parseColor("#F1F5F9"));
        } else {
            holder.itemView.setBackgroundColor(Color.WHITE);
        }
    }

    @Override
    public int getItemCount() {
        return notifications == null ? 0 : notifications.size();
    }

    static class NotiViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvContent, tvTime;
        ImageView imgIcon;

        public NotiViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNotiTitle);
            tvContent = itemView.findViewById(R.id.tvNotiContent);
            tvTime = itemView.findViewById(R.id.tvNotiTime);
            imgIcon = itemView.findViewById(R.id.imgNotiIcon);
        }
    }
}
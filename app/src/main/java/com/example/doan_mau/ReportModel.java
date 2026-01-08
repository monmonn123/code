package com.example.doan_mau;

import com.google.gson.annotations.SerializedName;

public class ReportModel {
    @SerializedName("_id")
    public String id;
    
    public String type; // user, post, comment
    public String targetId;
    public String reason;
    public String description;
    public String status;
    public String createdAt;

    // Chi tiết người báo cáo (Đã populate từ server)
    public UserDetail reporterId;
    
    // Chi tiết người bị báo cáo (Đã populate từ server)
    public UserDetail reportedUserId;

    public static class UserDetail {
        public String _id;
        public String hoTen;
        public String mssv;
        public String avatar;
        
        public String getDisplayName() {
            return (mssv != null ? mssv : "N/A") + " - " + (hoTen != null ? hoTen : "Ẩn danh");
        }
    }

    public String getFormattedDate() {
        if (createdAt != null && createdAt.length() >= 10) {
            String date = createdAt.substring(0, 10);
            String[] parts = date.split("-");
            if (parts.length == 3) return parts[2] + "/" + parts[1] + "/" + parts[0];
        }
        return createdAt;
    }

    public String getTypeName() {
        if (type == null) return "Báo cáo";
        switch (type) {
            case "user": return "Tài khoản";
            case "post": return "Bài viết";
            case "comment": return "Bình luận";
            default: return type;
        }
    }
}
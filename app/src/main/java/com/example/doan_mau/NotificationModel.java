package com.example.doan_mau;

import com.google.gson.annotations.SerializedName;
import java.util.Map;

public class NotificationModel {
    @SerializedName("_id")
    private String id;
    private String receiverId;
    private Map<String, String> senderId; // Chứa hoTen, mssv
    private String type; // approve, interaction, report, system
    private String action; // like, comment, approved, rejected, report_post
    private String content;
    private String relatedId;
    private boolean isRead;
    private String createdAt;

    public String getId() { return id; }
    public String getReceiverId() { return receiverId; }
    public Map<String, String> getSenderId() { return senderId; }
    public String getType() { return type; }
    public String getAction() { return action; }
    public String getContent() { return content; }
    public String getRelatedId() { return relatedId; }
    public boolean isRead() { return isRead; }
    public String getCreatedAt() { return createdAt; }

    public String getSenderName() {
        if (senderId != null && senderId.containsKey("hoTen")) {
            return senderId.get("hoTen");
        }
        return "Hệ thống";
    }
}
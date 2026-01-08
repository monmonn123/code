const mongoose = require('mongoose');

const reportSchema = new mongoose.Schema({
    reporterId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
    type: { 
        type: String, 
        enum: ['user', 'post', 'comment'], 
        required: true 
    },
    // ID của mục tiêu bị báo cáo (User ID, Post ID, hoặc Comment ID)
    targetId: { type: mongoose.Schema.Types.ObjectId, required: true }, 
    
    // Nếu báo cáo post/comment, lưu thêm ID bài viết gốc để Admin dễ xem
    relatedPostId: { type: mongoose.Schema.Types.ObjectId, ref: 'Question' },
    
    // Nếu báo cáo User, lưu ID user bị báo cáo
    reportedUserId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' },

    reason: { type: String, required: true },
    description: { type: String },
    status: {
        type: String,
        enum: ['pending', 'reviewed', 'resolved', 'rejected'],
        default: 'pending'
    },
    createdAt: { type: Date, default: Date.now }
});

module.exports = mongoose.model('Report', reportSchema);
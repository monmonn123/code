const mongoose = require('mongoose');

const messageSchema = new mongoose.Schema({
    userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' }, // Luôn là ID của Sinh viên
    senderId: { type: mongoose.Schema.Types.ObjectId, ref: 'User' }, // ID người gửi thực tế
    text: { type: String, required: true },
    sender: { type: String, enum: ['user', 'admin'], required: true }
}, { timestamps: true });

module.exports = mongoose.model('Message', messageSchema);
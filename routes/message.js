const express = require('express');
const router = express.Router();
const Message = require('../model/Message');
const User = require('../model/User');
const auth = require('../middleware/auth');
const mongoose = require('mongoose');

router.use(auth);

// [GET] /api/messages/conversations/:userId -> Lấy danh sách hội thoại
router.get('/conversations/:userId', async (req, res) => {
    try {
        const userId = new mongoose.Types.ObjectId(req.params.userId);
        const userRole = req.user.role;

        let aggregatePipeline = [];

        if (userRole === 'admin' || userRole === 'manager') {
            // ADMIN/MANAGER: Lấy tất cả tin nhắn từ người dùng (sender: 'user')
            aggregatePipeline = [
                { $match: { sender: 'user' } },
                { $sort: { createdAt: -1 } },
                {
                    $group: {
                        _id: "$senderId",
                        lastMessage: { $first: "$text" },
                        lastMessageTime: { $first: "$createdAt" }
                    }
                }
            ];
        } else {
            // USER: Lấy hội thoại của chính mình
            aggregatePipeline = [
                {
                    $match: {
                        $or: [{ userId: userId }, { senderId: userId }]
                    }
                },
                { $sort: { createdAt: -1 } },
                {
                    $group: {
                        _id: {
                            $cond: [
                                { $eq: ["$senderId", userId] },
                                "$userId",
                                "$senderId"
                            ]
                        },
                        lastMessage: { $first: "$text" },
                        lastMessageTime: { $first: "$createdAt" }
                    }
                }
            ];
        }

        // Chung cho cả 2: Lookup thông tin User
        aggregatePipeline.push(
            {
                $lookup: {
                    from: "users",
                    localField: "_id",
                    foreignField: "_id",
                    as: "userDetails"
                }
            },
            { $unwind: "$userDetails" },
            {
                $project: {
                    userId: "$_id",
                    userName: "$userDetails.hoTen",
                    userAvatar: "$userDetails.avatar",
                    lastMessage: 1,
                    lastMessageTime: 1
                }
            },
            { $sort: { lastMessageTime: -1 } }
        );

        const conversations = await Message.aggregate(aggregatePipeline);
        res.json({ success: true, conversations });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// Các API khác giữ nguyên (search, send, history)...
router.get('/search/:mssv', async (req, res) => {
    try {
        const user = await User.findOne({ mssv: req.params.mssv }).select('_id hoTen mssv avatar');
        if (!user) return res.status(404).json({ success: false, message: 'Không tìm thấy MSSV' });
        res.json({ success: true, user });
    } catch (error) { res.status(500).json({ success: false, error: error.message }); }
});

router.post('/send', async(req, res) => {
    try {
        const { receiverId, content } = req.body;
        const senderId = req.user.id;
        const newMessage = new Message({
            userId: receiverId,
            senderId: senderId,
            text: content,
            sender: req.user.role === 'admin' || req.user.role === 'manager' ? 'admin' : 'user'
        });
        await newMessage.save();
        res.status(201).json({ success: true, message: newMessage });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

router.get('/history/:senderId/:receiverId', async(req, res) => {
    try {
        const { senderId, receiverId } = req.params;
        const messages = await Message.find({
            $or: [
                { userId: receiverId, senderId: senderId },
                { userId: senderId, senderId: receiverId }
            ]
        }).sort({ createdAt: 'asc' });
        const formattedMessages = messages.map(m => ({
            senderId: m.senderId.toString(),
            content: m.text,
            createdAt: m.createdAt
        }));
        res.json({ success: true, messages: formattedMessages });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

module.exports = router;
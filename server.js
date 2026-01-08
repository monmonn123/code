require('dotenv').config();
const express = require('express');
const mongoose = require('mongoose');
const multer = require('multer');
const path = require('path');
const fs = require('fs');

const User = require('./model/User');
const Question = require('./model/Question');
const Report = require('./model/Report');
const Notification = require('./model/Notification');
const authRoutes = require('./routes/auth');
const aiChatRoutes = require('./routes/aiChat');
const messageRoutes = require('./routes/message');
const userRoutes = require('./routes/user');
const reportRoutes = require('./routes/report');
const notificationRoutes = require('./routes/notification');
const auth = require('./middleware/auth');
const { createNotification } = require('./controller/notificationController');

const app = express();

const uploadDir = 'uploads/';
if (!fs.existsSync(uploadDir)){
    fs.mkdirSync(uploadDir);
}

app.use('/uploads', express.static('uploads'));
app.use(express.json());

mongoose.connect(process.env.MONGO_URI || 'mongodb://localhost:27017/befinalproject')
    .then(() => console.log('MongoDB connected'))
    .catch(err => console.error('MongoDB connection error:', err));

app.use('/api/auth', authRoutes);
app.use('/api/chat', aiChatRoutes);
app.use('/api/messages', messageRoutes);
app.use('/api/users', userRoutes);
app.use('/api/reports', reportRoutes);
app.use('/api/notifications', notificationRoutes);

// --- 1. API HỎI ĐÁP (PUBLIC) ---
app.get('/api/questions/public', async(req, res) => {
    try {
        const publicPosts = await Question.find({ status: 'approved' })
            .populate('userId', 'mssv hoTen avatar')
            .populate('approvedBy', 'hoTen role')
            .populate({ path: 'comments.userId', select: 'mssv hoTen avatar' })
            .sort({ updatedAt: -1 });
        res.json(publicPosts);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// --- 2. API CHỜ DUYỆT (ADMIN/MANAGER) ---
app.get('/api/questions/pending', auth, async(req, res) => {
    try {
        const pendingPosts = await Question.find({ status: 'pending' })
            .populate('userId', 'mssv hoTen avatar')
            .sort({ createdAt: -1 });
        res.json(pendingPosts);
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// --- 3. API BÁO CÁO TỔNG HỢP (ADMIN/MANAGER) ---
app.get('/api/questions/reports/all', auth, async(req, res) => {
    try {
        const reports = await Report.find({})
            .populate('reporterId', 'hoTen mssv')
            .populate('reportedUserId', 'hoTen mssv email')
            .populate('relatedPostId', 'content image')
            .sort({ createdAt: -1 });
        res.json({ success: true, reports });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// --- 4. API DUYỆT BÀI VIẾT ---
app.put('/api/questions/approve/:id', auth, async(req, res) => {
    const { action, message, adminId } = req.body;
    try {
        const currentAdminId = adminId || req.user.id;
        const updateData = { 
            status: action, 
            adminMessage: message, 
            approvedBy: new mongoose.Types.ObjectId(currentAdminId) 
        };
        const question = await Question.findByIdAndUpdate(req.params.id, updateData, { new: true });
        if (question) {
            const statusText = action === 'approved' ? 'đã được duyệt' : 'bị từ chối';
            await createNotification(question.userId, currentAdminId, 'approve', action, `Bài viết của bạn ${statusText}. ${message ? 'Ghi chú: ' + message : ''}`, question._id);
        }
        res.json({ success: true, message: "Cập nhật thành công!" });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// --- 5. API NHẬT KÝ HOẠT ĐỘNG MANAGER ---
app.get('/api/questions/history/:adminId', auth, async(req, res) => {
    try {
        const history = await Question.find({ approvedBy: req.params.adminId })
            .populate('userId', 'hoTen mssv avatar')
            .sort({ updatedAt: -1 });
        res.json({ success: true, history });
    } catch (err) {
        res.status(500).json({ error: err.message });
    }
});

// --- 6. API ĐĂNG BÀI VIẾT ---
const storage = multer.diskStorage({
    destination: (req, file, cb) => { cb(null, 'uploads/'); },
    filename: (req, file, cb) => { cb(null, Date.now() + '-' + file.originalname); }
});
const upload = multer({ storage: storage });

app.post('/api/questions/post', upload.fields([{ name: 'image' }, { name: 'file' }]), async(req, res) => {
    try {
        const { userId, content } = req.body;
        const newQuestion = new Question({
            userId: userId,
            content: content,
            image: req.files['image'] ? req.files['image'][0].path.replace(/\\/g, '/') : null,
            file: req.files['file'] ? req.files['file'][0].path.replace(/\\/g, '/') : null
        });
        await newQuestion.save();
        res.status(201).json({ message: "Đã gửi bài thành công!" });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

// --- 7. TƯƠNG TÁC (LIKE/COMMENT/REPORT) ---
app.put('/api/questions/like/:id', auth, async(req, res) => {
    try {
        const { userId } = req.body;
        const question = await Question.findById(req.params.id);
        if (!question) return res.status(404).json({ message: "Không tìm thấy" });
        const isLiked = question.likes.includes(userId);
        if (isLiked) await Question.findByIdAndUpdate(req.params.id, { $pull: { likes: userId } });
        else {
            await Question.findByIdAndUpdate(req.params.id, { $push: { likes: userId }, $pull: { dislikes: userId } });
            await createNotification(question.userId, userId, 'interaction', 'like', `đã thích bài viết của bạn.`, question._id);
        }
        res.json({ success: true });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

app.post('/api/questions/comment/:id', auth, async(req, res) => {
    try {
        const { userId, text } = req.body;
        const question = await Question.findById(req.params.id);
        if (!question) return res.status(404).json({ message: "Không tìm thấy" });
        question.comments.push({ userId: new mongoose.Types.ObjectId(userId), text });
        await question.save();
        if (question.userId.toString() !== userId) {
            await createNotification(question.userId, userId, 'interaction', 'comment', `đã bình luận vào bài viết của bạn.`, question._id);
        }
        res.json({ success: true });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

app.post('/api/questions/report/:id', auth, async(req, res) => {
    try {
        const { reason, description } = req.body;
        const postId = req.params.id;
        const reporterId = req.user.id;
        const question = await Question.findById(postId);
        if (!question) return res.status(404).json({ message: "Không thấy bài" });
        const newReport = new Report({ reporterId, type: 'post', targetId: postId, relatedPostId: postId, reportedUserId: question.userId, reason, description });
        await newReport.save();
        await createNotification(question.userId, reporterId, 'report', 'report_post', `đã báo cáo bài viết của bạn: ${reason}`, postId);
        res.json({ success: true });
    } catch (err) { res.status(500).json({ error: err.message }); }
});

const PORT = process.env.PORT || 4000;
app.listen(PORT, () => {
    console.log(`Server is running on port ${PORT}`);
});
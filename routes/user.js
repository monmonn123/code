const express = require('express');
const router = express.Router();
const { getAllUsers, updateRole } = require('../controller/userController');
const auth = require('../middleware/auth');
const multer = require('multer');
const User = require('../model/User');

const storage = multer.diskStorage({
    destination: (req, file, cb) => { cb(null, 'uploads/'); },
    filename: (req, file, cb) => { cb(null, Date.now() + '-' + file.originalname); }
});
const upload = multer({ storage: storage });

// API Tìm kiếm người dùng theo MSSV (Dùng cho nhắn tin)
router.get('/search/:mssv', auth, async (req, res) => {
    try {
        const { mssv } = req.params;
        const user = await User.findOne({ mssv }).select('_id hoTen mssv avatar');
        
        if (!user) {
            return res.status(404).json({ success: false, message: 'Không tìm thấy người dùng với MSSV này' });
        }
        
        res.json({ success: true, user });
    } catch (error) {
        res.status(500).json({ success: false, error: error.message });
    }
});

// API cập nhật profile
router.put('/update-profile/:id', auth, upload.single('avatar'), async(req, res) => {
    try {
        const { hoTen, email, mssv } = req.body;
        const updateFields = {};
        if (hoTen) updateFields.hoTen = hoTen;
        if (email) updateFields.email = email;
        if (mssv) updateFields.mssv = mssv;
        if (req.file) updateFields.avatar = req.file.path.replace(/\\/g, '/');

        const updatedUser = await User.findByIdAndUpdate(req.params.id, { $set: updateFields }, { new: true }).select('-password');
        if (!updatedUser) return res.status(404).json({ success: false, message: "Không tìm thấy user" });
        res.json({ success: true, user: updatedUser });
    } catch (err) {
        res.status(500).json({ success: false, error: err.message });
    }
});

router.use(auth);
const requireAdmin = (req, res, next) => {
    if (!req.user || !req.user.role || req.user.role.toLowerCase() !== 'admin') {
        return res.status(403).json({ success: false, message: "Yêu cầu quyền admin." });
    }
    next();
};

router.get('/all', requireAdmin, getAllUsers);
router.put('/update-role', requireAdmin, updateRole);

module.exports = router;
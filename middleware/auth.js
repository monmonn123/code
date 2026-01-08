const jwt = require('jsonwebtoken');
const { verifyToken, JWT_SECRET } = require('../config/auth');
const User = require('../model/User');

const auth = async(req, res, next) => {
    try {
        const authHeader = req.header('Authorization');

        if (!authHeader) {
            return res.status(401).json({ success: false, message: 'Không có token' });
        }

        if (!authHeader.startsWith('Bearer ')) {
            return res.status(401).json({ success: false, message: 'Định dạng token không hợp lệ' });
        }

        const token = authHeader.slice(7, authHeader.length);
        let decoded;
        try {
            decoded = verifyToken(token);
        } catch (error) {
            return res.status(401).json({ success: false, message: 'Token không hợp lệ hoặc hết hạn' });
        }

        // Kiểm tra admin hệ thống
        if (decoded.userId === "000000000000000000000001") {
            req.user = { id: "000000000000000000000001", hoTen: "Quản trị viên", role: "admin" };
            return next();
        }

        const user = await User.findById(decoded.userId).select('-password');

        if (!user) {
            return res.status(401).json({ success: false, message: 'User không tồn tại' });
        }

        // ĐÃ XÓA DÒNG GÁN CỨNG ADMIN CHO abcd@gmail.com

        console.log('Auth Info: User authenticated:', user.email, '| Role:', user.role);
        
        req.user = {
            id: user._id,
            email: user.email,
            hoTen: user.hoTen,
            role: user.role
        };

        next();
    } catch (error) {
        res.status(401).json({ success: false, message: 'Lỗi xác thực: ' + error.message });
    }
};

module.exports = auth;
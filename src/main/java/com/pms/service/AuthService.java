package com.pms.service;

import com.pms.dao.UserDAO;
import com.pms.model.User;
import com.pms.util.PasswordUtil;
import com.pms.util.Validator;
import com.pms.dao.ActivityLogDAO;

public class AuthService {
    private final UserDAO userDAO = new UserDAO();

    public User login(String username, String password) throws Exception {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new IllegalArgumentException("أدخل اسم المستخدم وكلمة المرور.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null || !PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("اسم المستخدم أو كلمة المرور غير صحيحة.");
        }
        new ActivityLogDAO().add(user.getId(), user.getUsername(), "تسجيل دخول", "نجاح");
        return user;
    }

    public void register(String fullName, String username, String email, String password, String confirm)
            throws Exception {
        if (isBlank(fullName) || isBlank(username) || isBlank(email) || isBlank(password) || isBlank(confirm)) {
            throw new IllegalArgumentException("جميع الحقول مطلوبة.");
        }
        if (!Validator.isEmail(email.trim())) {
            throw new IllegalArgumentException("صيغة البريد الإلكتروني غير صحيحة.");
        }
        if (password.length() < 8) {
            throw new IllegalArgumentException("يجب أن تتكون كلمة المرور من 8 أحرف على الأقل.");
        }
        if (!password.equals(confirm)) {
            throw new IllegalArgumentException("كلمة المرور وتأكيدها غير متطابقين.");
        }
        if (userDAO.usernameExists(username.trim())) {
            throw new IllegalArgumentException("اسم المستخدم مستخدم بالفعل.");
        }
        if (userDAO.emailExists(email.trim())) {
            throw new IllegalArgumentException("البريد الإلكتروني مسجل بالفعل.");
        }
        User user = new User();
        user.setFullName(fullName.trim());
        user.setUsername(username.trim());
        user.setEmail(email.trim());
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        userDAO.create(user);
        new ActivityLogDAO().add(null, username.trim(), "إنشاء حساب", "تسجيل مستخدم جديد");
    }

    private boolean isBlank(String value) { return value == null || value.isBlank(); }
}

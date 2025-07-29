package com.cmp.dao;

import com.cmp.util.DBHelper;

import java.sql.SQLException;

public class UserDao {
    private DBHelper dbHelper = new DBHelper();

    public int updateAvatar(int userId, String avatar) throws SQLException {
        String sql = "UPDATE user SET avatar = ? WHERE id = ?";
        return dbHelper.update(sql, avatar, userId);
    }

    // 修改邮箱
    public int updateEmail(int userId, String email) throws SQLException {
        String sql = "UPDATE user SET email = ? WHERE id = ?";
        return dbHelper.update(sql, email, userId);
    }

    // 检查密码是否正确
    public boolean checkPassword(int userId, String password) throws SQLException {
        String sql = "SELECT password FROM user WHERE id = ?";
        String dbPassword = (String) dbHelper.querySingle(sql, userId).get("password");

        // 密码验证逻辑，假设采用了简单的加密验证
        return password.equals(dbPassword);
    }

    // 修改密码
    public int updatePassword(int userId, String newPassword) throws SQLException {
        String sql = "UPDATE user SET password = ? WHERE id = ?";
        return dbHelper.update(sql, newPassword, userId);
    }

}

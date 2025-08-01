package com.cmp.dao;

import com.cmp.util.DBHelper;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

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


    public int countTotalUsers() {
        String sql = "SELECT COUNT(*) FROM user";
        return count(sql);
    }

    public int countRegisteredUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE registered = TRUE";
        return count(sql);
    }

    public int countUnactivatedUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE registered = FALSE";
        return count(sql);
    }

    public int countTodayRegisteredUsers() {
        String sql = "SELECT COUNT(*) FROM user WHERE DATE(register_time) = CURDATE()";
        return count(sql);
    }

    private int count(String sql) {
        List<Map<String, Object>> result = dbHelper.query(sql);
        if (result.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(result.get(0).get("COUNT(*)").toString());
    }

    // 获取注册用户的总天数
    public int getRegisteredDays(int userId) {
        String sql = "SELECT DATEDIFF(CURDATE(), register_time) AS days FROM user WHERE id = ?";
        try {
            // Using DBHelper to get the value from the query
            Object result = dbHelper.getValue(sql, userId);
            if (result != null) {
                return Integer.parseInt(result.toString()); // Convert result to an integer
            }
            return 0; // Return 0 if no result
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching registered days from the database", e);
        }
    }

}

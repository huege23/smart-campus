package com.cmp.biz;
import com.cmp.util.DBHelper;
import com.cmp.util.PasswordUtil;
import com.cmp.vo.Result;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

public class SignBiz {
    private static final Logger logger = Logger.getLogger(SignBiz.class.getName());
    private final DBHelper db = new DBHelper();

    // 学生登录验证
    public Result studentLogin(String studentId, String password, String inputVcode, String sessionVcode) {
        // 参数校验
        if (isEmpty(studentId)) {
            return new Result(-1, "学号不能为空", null);
        }
        if (isEmpty(password)) {
            return new Result(-1, "密码不能为空", null);
        }
        if (isEmpty(inputVcode)) {
            return new Result(-1, "验证码不能为空", null);
        }

        // 验证码校验
        if (isEmpty(sessionVcode)) {
            return new Result(-2, "验证码已过期，请刷新", null);
        }
        if (!inputVcode.equalsIgnoreCase(sessionVcode)) {
            return new Result(-3, "验证码错误", null);
        }

        try {
            // 1. 检查用户是否存在且已注册
            String checkUserSql = "SELECT COUNT(*) FROM user WHERE user_code = ? AND registered = TRUE";
            int userCount = db.count(checkUserSql, studentId);

            if (userCount <= 0) {
                // 更详细的错误区分
                String checkUnregisteredSql = "SELECT COUNT(*) FROM user WHERE user_code = ? AND registered = FALSE";
                if (db.count(checkUnregisteredSql, studentId) > 0) {
                    return new Result(-4, "该账号未注册，请先完成注册", null);
                }
                return new Result(-1, "学号不存在", null);
            }

             // 2. 获取用户数据
            String loginSql = "SELECT id, user_code, class_name, name, avatar, email, role, password FROM user WHERE user_code = ?";
            List<Map<String, Object>> userList = db.query(loginSql, studentId);

            if (!userList.isEmpty()) {
                Map<String, Object> userInfo = userList.get(0);
                String storedPassword = (String) userInfo.get("password");

                // 如果数据库中存储的密码是明文密码，则加密并更新数据库
                if (!isEncrypted(storedPassword)) {
                    // 明文密码 -> 加密
                    String hashedPassword = PasswordUtil.encryptPassword(storedPassword);
                    updatePassword(studentId, hashedPassword); // 更新密码为加密后的密码
                    storedPassword = hashedPassword; // 更新当前验证密码为加密密码
                }

                // 验证密码
                if (PasswordUtil.checkPassword(password, storedPassword)) {
                    // 记录登录日志
                    return new Result(1, "登录成功", userInfo);
                } else {
                    // 记录失败尝试
                    return new Result(-1, "密码错误", null);
                }
            } else {
                return new Result(-1, "学号或密码错误", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.severe("学生登录异常: " + e.getMessage());
            return new Result(-500, "系统异常，请稍后再试", null);
        }
    }

    // 管理员登录验证
    public Result adminLogin(String adminId, String name, String password) {
        // 参数校验
        if (isEmpty(adminId)) {
            return new Result(-1, "工号不能为空", null);
        }
        if (isEmpty(name)) {
            return new Result(-1, "姓名不能为空", null);
        }
        if (isEmpty(password)) {
            return new Result(-1, "密码不能为空", null);
        }

        try {
            String sql = "SELECT id, user_code, name, avatar, email, role FROM user " +
                    "WHERE user_code = ? AND name = ? AND password = ? AND role = 1";
            List<Map<String, Object>> result = db.query(sql, adminId, name, password);

            if (!result.isEmpty()) {
                Map<String, Object> adminInfo = result.get(0);
                // 验证是否为管理员
                if (Integer.parseInt(adminInfo.get("role").toString()) != 1) {
                    return new Result(-1, "无管理员权限", null);
                }
                return new Result(1, "登录成功", adminInfo);
            } else {
                return new Result(-1, "工号或密码错误", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.severe("管理员登录异常: " + e.getMessage());
            return new Result(-500, "系统错误，请稍后再试", null);
        }
    }
    // 判断密码是否已经加密
    private boolean isEncrypted(String password) {
        return password != null && password.startsWith("$2a$"); // BCrypt 的加密密码通常以 "$2a$" 开头
    }

    // 更新数据库中的密码为加密密码
    private void updatePassword(String studentId, String hashedPassword) {
        String updateSql = "UPDATE user SET password = ? WHERE user_code = ?";
        db.update(updateSql, hashedPassword, studentId);
    }




    // 辅助方法：检查字符串是否为空
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.EmailHelper;
import com.cmp.util.PasswordUtil;
import com.cmp.vo.Result;

import java.util.List;
import java.util.Map;

public class ResetPwdBiz {
    DBHelper db = new DBHelper();
    /**
     * 发送重置密码验证码
     */
    public Result sendResetCode(String studentId, String email, String vcode) {
        try {
            // 参数校验
            if (isEmpty(studentId)) {
                return new Result(-1, "学号不能为空", null);
            }
            if (isEmpty(email) || !isValidEmail(email)) {
                return new Result(-1, "邮箱格式不正确", null);
            }

            // 验证学号和邮箱是否匹配
            String sql = "SELECT * FROM user WHERE user_code = ? AND email = ?";
            if (db.count(sql, studentId, email) <= 0) {
                return new Result(-1, "学号与邮箱不匹配", null);
            }
            //验证码校验
            if (isEmpty(vcode)) {
                return new Result(-1, "验证码不能为空", null);
            }
            if (!EmailHelper.verifyCode(email, vcode)) {
                return new Result(-2, "验证码错误或已过期", null);
            }
            return new Result(1, "验证成功", null);
        } catch (Exception e) {
            return new Result(-500, "系统异常: " + e.getMessage(), null);
        }
    }

    /**
     * 重置密码
     */
    public Result resetPassword(String studentId, String newPassword, String confirmPassword) {

        if (isEmpty(newPassword) || newPassword.length() < 6) {
            return new Result(-1, "密码长度不能少于6位", null);
        }
        if (!newPassword.equals(confirmPassword)) {
            return new Result(-1, "新密码和确认密码不一致", null);
        }
        // 更新密码
//        String sql = "SELECT * FROM user WHERE user_code = ? AND password = ?";
//        if (db.count(sql, studentId, newPassword) > 0) {
//            return new Result(-1, "新密码不能和旧密码相同", null);
//        }

        // 验证旧密码是否正确
        String checkOldPasswordSql = "SELECT password FROM user WHERE user_code = ?";
        List<Map<String, Object>> userList = db.query(checkOldPasswordSql, studentId);
        if (userList.isEmpty()) {
            return new Result(-1, "学号不存在", null);
        }
        String storedPassword = (String) userList.get(0).get("password");

        // 密码和旧密码不能相同
        if (PasswordUtil.checkPassword(newPassword, storedPassword)) {
            return new Result(-1, "新密码不能与旧密码相同", null);
        }


        String hashedPassword = PasswordUtil.encryptPassword(newPassword);

        String updateSql = "UPDATE user SET password = ? WHERE user_code = ?";
        int affected = db.update(updateSql, hashedPassword, studentId);
        return affected > 0
                ? new Result(1, "密码修改成功，请重新登录！", null)
                : new Result(-1, "密码重置失败", null);
    }
    // 邮箱格式验证
    private boolean isValidEmail(String email) {
        return email.matches("^[\\w-_.+]*[\\w-_.]@([\\w]+\\.)+[\\w]+[\\w]$");
    }

    // 检查字符串是否为空
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
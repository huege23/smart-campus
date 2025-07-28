package com.cmp.biz;
import com.cmp.util.DBHelper;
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

            // 2. 验证账号密码
            String loginSql = "SELECT id, user_code, class_name, name, avatar, email, role FROM user WHERE user_code = ? AND password = ?";
            List<Map<String, Object>> userList = db.query(loginSql, studentId, password);

            if (!userList.isEmpty()) {
                Map<String, Object> userInfo = userList.get(0);
                // TODO 建立会话
//                request.getSession().setAttribute("currentUser", userInfo);
                // 记录登录日志
                return new Result(1, "登录成功", userInfo);
            } else {
                // 记录失败尝试

                return new Result(-1, "密码错误", null);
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



    // 辅助方法：检查字符串是否为空
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
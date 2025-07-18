package com.cmp.biz;
import com.cmp.util.DBHelper;
import com.cmp.util.EmailHelper;
import com.cmp.vo.Result;

public class RegisterBiz {
    DBHelper db = new DBHelper();

    public Result registerStudent(String studentId, String realName,
                                  String password, String email, String vcode) {
        // 1. 参数校验
        if (isEmpty(studentId)) {
            return new Result(-1, "学号不能为空", null);
        }
        if (isEmpty(realName)) {
            return new Result(-1, "真实姓名不能为空", null);
        }
        if (isEmpty(password)) {
            return new Result(-1, "密码不能为空", null);
        }
        if (isEmpty(email)) {
            return new Result(-1, "邮箱不能为空", null);
        }
        if (isEmpty(vcode)) {
            return new Result(-1, "验证码不能为空", null);
        }
        // 2. 密码复杂度检查
        if (password.length() < 6) {
            return new Result(-1, "密码长度不能少于6位", null);
        }
        // 3. 邮箱格式验证
        if (!isValidEmail(email)) {
            return new Result(-1, "邮箱格式不正确", null);
        }
        // 4. 验证码校验
        if (!EmailHelper.verifyCode(email, vcode)) {
            return new Result(-2, "验证码错误或已过期", null);
        }
        // 调用检查方法并返回结果
        return checkIfStudentExists(studentId, realName, password, email);
    }

    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }

    private boolean isValidEmail(String email) {
        String regex = "^[\\w-_.+]*[\\w-_.]@([\\w]+\\.)+[\\w]+[\\w]$";
        return email.matches(regex);
    }
    private Result checkIfStudentExists(String studentId, String realName,
                                        String password, String email) {
        try {
            // 1. 检查学号是否存在
            String checkIdSql = "SELECT * FROM user WHERE user_code = ?";
            int idCount = db.count(checkIdSql, studentId);

            if (idCount == 0) {
                return new Result(-1, "非法账号", null);
            }
            // 2. 检查是否已注册
            String checkStatusSql = "SELECT * FROM user WHERE user_code = ? AND registered = TRUE";
            int registeredCount = db.count(checkStatusSql, studentId);

            if (registeredCount > 0) {
                return new Result(-1, "该账号已被注册", null);
            }

            // 3. 保存学生信息
            boolean success = saveStudent(studentId, realName, password, email);
            return success ?
                    new Result(1, "注册成功", null) :
                    new Result(0, "注册失败，请重试", null);
        } catch (Exception e) {
            return new Result(-500, "系统错误: " + e.getMessage(), null);
        }
    }

    private boolean saveStudent(String studentId, String realName,
                                String password, String email) {
        String sql = "UPDATE user SET name=?, password=?, email=?, register_time=NOW(), registered=TRUE WHERE user_code=?";
        return db.update(sql, realName, password, email, studentId) > 0;
    }
}
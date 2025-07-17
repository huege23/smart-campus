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
        // 5. 业务逻辑
        try {
            // 检查学号或邮箱是否已注册
            if (checkIfStudentExists(studentId, email)) {
                return new Result(0, "学号或邮箱已被注册", null);
            }
            // 保存学生信息
            boolean success = saveStudent(studentId, realName, password, email);
            return success ?
                    new Result(1, "注册成功", null) :
                    new Result(0, "注册失败，请重试", null);

        } catch (Exception e) {
            return new Result(-1, "系统错误: " + e.getMessage(), null);
        }
    }

    // 辅助方法：检查字符串是否为空
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
    // 邮箱格式验证
    private boolean isValidEmail(String email) {
        String regex = "^[\\w-_.+]*[\\w-_.]@([\\w]+\\.)+[\\w]+[\\w]$";
        return email.matches(regex);
    }

    private boolean checkIfStudentExists(String studentId, String email) {
        try {
            // 1. 首先检查学号是否存在
            String checkIdSql = "select * from student where user_code = ?";
            int idCount = db.count(checkIdSql, studentId);
            // 如果没有这个学号，就是非法账号
            if (idCount == 0) {
                return true; // 表示非法账号
            }
            // 2. 检查这个学号是否已经注册过邮箱
            String checkEmailSql = "select * from student where user_code = ? and email is not null";
            int emailCount = db.count(checkEmailSql, studentId);
            // 3. 判断逻辑
            if (emailCount == 0) {
                // 有学号但没注册邮箱
                return false; // 可以继续注册流程
            } else {
                // 学号和邮箱都已存在
                return true; // 已经注册过
            }
        } catch (Exception e) {
            e.printStackTrace();
            // 查询出错时保守处理，返回true阻止注册
            return true;
        }
    }

    private boolean saveStudent(String studentId, String realName,
                                String password, String email) {
        String sql = "update user set user_code=?, name=?, password=?, email=? where user_code = ?";
        db.update(sql, studentId, realName, password, email, studentId);
        return true;
    }
}
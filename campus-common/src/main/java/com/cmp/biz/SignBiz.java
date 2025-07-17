package com.cmp.biz;
import com.cmp.util.DBHelper;
import com.cmp.vo.Result;

import java.util.List;
import java.util.Map;

public class SignBiz {
    DBHelper db = new DBHelper();
    // 学生登录验证
    public Result StudentLogin(String id, String name, String pwd, String vcode, String sessionVcode) {
        // 参数校验
        if (isEmpty(id)) {
            return new Result(-1, "学号不能为空", null);
        }
        if (isEmpty(name)) {
            return new Result(-1, "姓名不能为空", null);
        }
        if (isEmpty(pwd)) {
            return new Result(-1, "密码不能为空", null);
        }
        if (isEmpty(vcode)) {
            return new Result(-1, "验证码不能为空", null);
        }

        // 验证码校验
        if (sessionVcode == null) {
            return new Result(-2, "验证码已过期", null);
        }
        if (!vcode.equalsIgnoreCase(sessionVcode)) {
            return new Result(-3, "验证码错误", null);
        }

        // 替换为数据库查询
        if ("001".equals(id) && "student".equals(name) && "1234".equals(pwd)) {
            return new Result(1, "学生登录成功", null);
        }

        return new Result(0, "学号或密码错误", null);
    }

    // 管理员登录验证
    public Result AdminLogin(String id, String name, String pwd) {
        // 参数校验
        if (isEmpty(id)) {
            return new Result(-1, "工号不能为空", null);
        }
        if (isEmpty(name)) {
            return new Result(-1, "姓名不能为空", null);
        }
        if (isEmpty(pwd)) {
            return new Result(-1, "密码不能为空", null);
        }
        try {
            String sql = "select * from user where user_code = ? and name = ? and password = ?";
            List<Map<String, Object>> result = db.query(sql, id, name, pwd);
            System.out.println("参数："+id+ name+ pwd);
            System.out.println("结果："+result);
            if (!result.isEmpty()) {
                Map<String, Object> user = result.get(0);
                return new Result(1, "登录成功", user);
            } else {
                // 登录失败
                return new Result(0, "工号或密码错误", null);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(-1, "系统错误，请稍后再试", null);
        }
    }

    // 辅助方法：检查字符串是否为空
    private boolean isEmpty(String str) {
        return str == null || str.trim().isEmpty();
    }
}
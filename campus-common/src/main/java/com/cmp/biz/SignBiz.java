package com.yc.campus.biz;
import com.yc.campus.util.Utils;
import com.yc.campus.vo.Result;

public class SignBiz {

    // 学生登录验证
    public Result StudentLogin(String id, String name, String pwd, String vcode, String sessionVcode) {
        // 参数校验
        Utils.checkEmpty(id, "学号不能为空");
        Utils.checkEmpty(name, "姓名不能为空");
        Utils.checkEmpty(pwd, "密码不能为空");
        Utils.checkEmpty(vcode, "验证码不能为空");
        // 验证码校验
        if (sessionVcode == null) {
            return new Result(-2, "验证码已过期", null);
        }
        if (!vcode.equalsIgnoreCase(sessionVcode)) {
            return new Result(-3, "验证码错误", null);
        }

        // 实际业务验证（应替换为数据库查询）
        if ("001".equals(id) && "admin".equals(name) && "123".equals(pwd)) {
            return new Result(1, "学生登录成功", null);
        }

        return new Result(0, "学号或密码错误", null);
    }

    // 管理员登录验证
    public Result AdminLogin(String id, String name, String pwd) {
        // 参数校验
        Utils.checkEmpty(id, "工号不能为空");
        Utils.checkEmpty(name, "姓名不能为空");
        Utils.checkEmpty(pwd, "密码不能为空");

        // 实际业务验证（等会儿替换为数据库查询）
        if ("001".equals(id) && "admin".equals(name) && "123".equals(pwd)) {
            return new Result(1, "管理员登录成功", null);
        }

        return new Result(0, "工号或密码错误", null);
    }
}

package com.cmp.servlet;

import com.cmp.biz.RegisterBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {
    private final RegisterBiz registerBiz = new RegisterBiz();
    public RegisterServlet() {

    }
    /**
     * 学生注册接口
     */
    public Result register(HttpServletRequest request, HttpServletResponse response) {
        // 1. 获取参数
        String studentId = request.getParameter("studentId");
        String realName = request.getParameter("realName");
        String password = request.getParameter("password");
        String email = request.getParameter("email");
        String vcode = request.getParameter("vcode");

        // 2. 调用业务层
        return registerBiz.registerStudent(studentId, realName, password, email, vcode);
    }

}
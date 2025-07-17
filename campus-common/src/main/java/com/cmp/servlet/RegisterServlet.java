package com.cmp.servlet;

import com.cmp.biz.RegisterBiz;
import com.cmp.vo.Result;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private final Gson gson = new Gson();
    private final RegisterBiz registerBiz = new RegisterBiz();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");

        try {
            // 1. 获取参数
            String studentId = request.getParameter("studentId");
            String realName = request.getParameter("realName");
            String password = request.getParameter("password");
            String email = request.getParameter("email");
            String vcode = request.getParameter("vcode");

            // 2. 调用业务层
            Result result = registerBiz.registerStudent(
                    studentId, realName, password, email, vcode
            );

            // 3. 返回响应
            response.getWriter().print(gson.toJson(result));
        } catch (Exception e) {
            response.getWriter().print(gson.toJson(
                    new Result(0, "请求处理异常", null)
            ));
        }
    }
}
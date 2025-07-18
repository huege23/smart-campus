package com.cmp.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

/**
 * 检查当前登录用户
 */
@WebServlet("/user/info")
public class LoginStatusServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Object currentUser = req.getSession().getAttribute("currentUser");

        resp.setContentType("application/json;charset=utf-8");
        if (currentUser == null) {
            resp.getWriter().write("{\"code\":-1, \"msg\":\"未登录\"}");
        } else {
            // 返回当前登录用户信息
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            resp.getWriter().write(mapper.writeValueAsString(
                    new com.cmp.vo.Result(1, "已登录", currentUser)
            ));
        }
    }
}

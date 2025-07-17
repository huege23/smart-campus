package com.cmp.servlet;
import com.google.gson.Gson;
import com.cmp.biz.SignBiz;
import com.cmp.vo.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/sign")
public class SignServlet extends HttpServlet {
    private final SignBiz signBiz = new SignBiz();
    private final Gson gson = new Gson();

    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String type = req.getParameter("type"); // 区分登录类型
        String id = req.getParameter("id");
        String name = req.getParameter("name");
        String pwd = req.getParameter("pwd");
        String vcode = req.getParameter("vcode");

        Result result;
        HttpSession session = req.getSession();

        // 检查type参数
        if (type == null || (!"student".equals(type) && !"admin".equals(type))) {
            result = new Result(-1, "无效的登录类型", null);
        } else if ("student".equals(type)) {
            // 学生登录
            String sessionVcode = (String) session.getAttribute("vcode");
            result = signBiz.StudentLogin(id, name, pwd, vcode, sessionVcode);
        } else {
            // 管理员登录
            result = signBiz.AdminLogin(id, name, pwd);
        }

        // 返回JSON结果
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        resp.getWriter().print(gson.toJson(result));
    }
}
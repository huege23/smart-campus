package com.yc.campus.servlet;
import com.google.gson.Gson;
import com.yc.campus.biz.SignBiz;
import com.yc.campus.vo.Result;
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

        if ("student".equals(type)) {
            // 学生登录
            String sessionVcode = (String) session.getAttribute("vcode");
            result = signBiz.StudentLogin(id, name, pwd, vcode, sessionVcode);
        } else if ("admin".equals(type)) {
            result = signBiz.AdminLogin(id, name, pwd);
        } else {
            result = new Result(-1, "无效的登录类型", null);
        }
        // 返回JSON结果
        resp.getWriter().print(gson.toJson(result));
    }
}
package com.cmp.servlet;

import com.cmp.biz.SignBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 区分为用户和管理员不同的路径
 */
@WebServlet("/sign/*")
public class SignServlet extends BaseServlet {
    private final SignBiz signBiz = new SignBiz();

    /**
     * 学生登录接口
     * 路径: POST sign/student
     */
    public Result student(HttpServletRequest req, HttpServletResponse resp) {
        HttpSession session = req.getSession();
        String sessionVcode = (String) session.getAttribute("vcode");


        Result result = signBiz.studentLogin(
                req.getParameter("id"),
                req.getParameter("pwd"),
                req.getParameter("vcode"),
                sessionVcode
        );
        if (result.getCode() == 1) {
            req.getSession().setAttribute("currentUser", result.getData());
        }
        return result;
    }

    /**
     * 管理员登录接口
     * 路径: POST sign/admin
     */
    public Result admin(HttpServletRequest req, HttpServletResponse resp) {
        Result result = signBiz.adminLogin(
                req.getParameter("id"),
                req.getParameter("name"),
                req.getParameter("pwd")
        );
        if (result.getCode() == 1) {
            // 登录成功，写入 Session
            req.getSession().setAttribute("currentUser", result.getData());
        }
        return result;

    }
}
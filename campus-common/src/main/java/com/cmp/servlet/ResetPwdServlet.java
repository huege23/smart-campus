package com.cmp.servlet;

import com.cmp.biz.ResetPwdBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/reset/*")
public class ResetPwdServlet extends BaseServlet {
    private final ResetPwdBiz resetPwdBiz = new ResetPwdBiz();

    /**
     * 发送重置密码验证码
     * 路径: POST reset/code
     */
    public Result code(HttpServletRequest req, HttpServletResponse resp) {
        return resetPwdBiz.sendResetCode(
                req.getParameter("studentId"),
                req.getParameter("email"),
                req.getParameter("fgtvcode")
        );
    }

    /**
     * 重置密码
     * 路径: POST reset/password
     */
    public Result password(HttpServletRequest req, HttpServletResponse resp) {

        return resetPwdBiz.resetPassword(
                req.getParameter("studentId"),
                req.getParameter("newPassword"),
                req.getParameter("confirmPassword")
        );
    }
}
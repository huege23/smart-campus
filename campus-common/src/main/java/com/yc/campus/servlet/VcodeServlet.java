package com.yc.campus.servlet;

import com.yc.campus.util.VerifyCodeUtils;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/*
* 用户密码安全问题
* 用户名加密码
* 生成图片验证码
* */
@WebServlet("/vcode")
public class VcodeServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        //获取会话
        HttpSession session = request.getSession();
        //生成验证码
        String code = VerifyCodeUtils.outputImage(response);
        //保存验证码到session中
        session.setAttribute("vcode",code);
    }
}






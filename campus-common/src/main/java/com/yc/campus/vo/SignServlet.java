package com.yc.campus.vo;

import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet({"/sign"})
public class SignServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("application/json;charset=utf-8");
        Gson gson = new Gson();

        // 获取参数时应该先设置字符编码
        req.setCharacterEncoding("UTF-8");
        String id = req.getParameter("id");
        String name = req.getParameter("name");
        String pwd = req.getParameter("pwd");
        String vcode = req.getParameter("vcode");

        // 校验验证码
        HttpSession session = req.getSession();
        String scode = (String) session.getAttribute("vcode");
        session.removeAttribute("vcode"); // 验证后立即移除

        if(vcode == null || vcode.trim().isEmpty()){
            gson.toJson(new Result(-1,"请输入验证码！",null), resp.getWriter());
            return;
        }
        if(scode == null){
            gson.toJson(new Result(-2,"验证码已经过期！",null), resp.getWriter());
            return;
        }
        if(!vcode.equalsIgnoreCase(scode)){
            gson.toJson(new Result(-3,"验证码输入错误！",null), resp.getWriter());
            return;
        }
        // 实际业务逻辑要从数据库验证
        if("001".equals(id) && "admin".equals(name) && "123".equals(pwd)){
            gson.toJson(new Result(1,"登录成功！",null), resp.getWriter());
        } else {
            gson.toJson(new Result(0,"用户名或密码错误！",null), resp.getWriter());
        }
    }
}
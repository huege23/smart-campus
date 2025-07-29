package com.cmp.servlet;

import com.cmp.biz.UserBiz;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Map;

@WebServlet("/user/settings/*")
public class UserSettingsServlet extends BaseServlet{
    private UserBiz userBiz = new UserBiz(); // 业务层对象

    // 修改邮箱
    public Object modifyEmail(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        String email = req.getParameter("email");
        String vcode = req.getParameter("vcode");  // 用户提供的验证码

        // 调用业务层方法处理
        Result result = userBiz.modifyEmail(userId, email, vcode);
        if (result.getCode() == 1){
            Object currentUser = req.getSession().getAttribute("currentUser");
            if (currentUser instanceof Map) {
                Map<String, Object> userMap = (Map<String, Object>) currentUser;
                userMap.put("email", email);  // 更新邮箱
                req.getSession().setAttribute("currentUser", userMap);  // 更新会话中的用户信息
            }
        }
        return result;
    }

    // 修改密码
    public Object modifyPassword(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        String newPassword = req.getParameter("newPassword");

        // 调用业务层方法处理
        Result result = userBiz.modifyPassword(userId, newPassword);

        return result;
    }

    // 修改邮箱
    public Object updateAvatar(HttpServletRequest req, HttpServletResponse resp) throws Exception {
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        String avatar = req.getParameter("avatar");

        // 调用业务层方法处理
        Result result = userBiz.updateAvatar(userId, avatar) ;
        if (result.getCode() == 1){
            Object currentUser = req.getSession().getAttribute("currentUser");
            if (currentUser instanceof Map) {
                Map<String, Object> userMap = (Map<String, Object>) currentUser;
                userMap.put("avatar", avatar);  // 更新邮箱
                req.getSession().setAttribute("currentUser", userMap);  // 更新会话中的用户信息
            }
        }
        return result;
    }



}

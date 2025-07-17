package com.cmp.servlet;

import com.cmp.util.EmailHelper;
import com.cmp.vo.Result;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet("/EmailServlet")
public class EmailServlet extends HttpServlet {
    Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json;charset=UTF-8");
        String email = request.getParameter("email");

        // 1. 检查邮箱是否为空
        if (email == null || email.trim().isEmpty()) {
            sendResponse(response, new Result(0, "邮箱不能为空", null));
            return;
        }
        if(!isValidEmail(email)){
            sendResponse(response, new Result(0, "邮箱格式错误", null));
            return;
        }
        try {
            // 2. 发送验证码
            String verificationCode = EmailHelper.Send(email);
            if ("发送失败".equals(verificationCode)) {
                sendResponse(response, new Result(0, "验证码发送失败", null));
            } else {
                sendResponse(response, new Result(1, "验证码已发送", null));
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(response, new Result(0, "服务器异常", null));
        }
    }
    // 邮箱格式验证
    private boolean isValidEmail(String email) {
        String regex = "^[\\w-_.+]*[\\w-_.]@([\\w]+\\.)+[\\w]+[\\w]$";
        return email.matches(regex);
    }
    // 使用 Gson 序列化 Result 对象
    private void sendResponse(HttpServletResponse response, Result result) throws IOException {
        response.getWriter().print(gson.toJson(result));
    }
}
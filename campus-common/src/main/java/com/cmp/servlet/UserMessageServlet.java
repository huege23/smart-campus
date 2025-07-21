package com.cmp.servlet;


import com.cmp.biz.MessageBiz;
import com.cmp.util.SessionUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/user/messages/*")
public class UserMessageServlet extends BaseServlet {
    private final MessageBiz biz = new MessageBiz();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule()) // 添加 Java 8 日期时间支持
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 禁用时间戳

    // 获取未读消息数量
    public void getUnreadCount(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        int unreadCount = biz.getUnreadCount(userId);  // 获取未读消息数量

        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), Map.of("count", unreadCount));  // 返回未读消息数
    }

    // 查询消息
    public void queryMessages(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        String title = req.getParameter("title");
        String typeStr = req.getParameter("type");
        String startDate = req.getParameter("startDate");
        String endDate = req.getParameter("endDate");
        int page = Integer.parseInt(req.getParameter("page"));
        int pageSize = Integer.parseInt(req.getParameter("pageSize"));

        Integer type = null;
        if ("ALL".equals(typeStr)) {
            type = -1;
        } else if (typeStr != null) {
            try {
                type = Integer.parseInt(typeStr);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        try {
            // 获取分页消息
            Map<String, Object> result = (Map<String, Object>) biz.queryUserMessages(userId, title, type, startDate, endDate, page, pageSize);

            resp.setContentType("application/json;charset=utf-8");
            mapper.writeValue(resp.getWriter(), result);
        } catch (Exception e) {
            e.printStackTrace();
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            Map<String, Object> error = new HashMap<>();
            error.put("code", 0);
            error.put("message", "查询失败: " + e.getMessage());
            mapper.writeValue(resp.getWriter(), error);
        }
    }

    // 标记消息为已读
    public void markAsRead(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int messageId = Integer.parseInt(req.getParameter("messageId"));
        int userId = SessionUtils.getCurrentUserId(req.getSession());

        // 调用业务层将消息标记为已读
        boolean success = biz.markMessageAsRead(messageId, userId);

        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), Map.of("success", success));
    }
}


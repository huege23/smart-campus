package com.cmp.servlet;


import com.cmp.biz.MessageBiz;
import com.cmp.util.SessionUtils;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/user/messages/*")
public class UserMessageServlet extends BaseServlet {
    private final MessageBiz biz = new MessageBiz();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule()) // 添加 Java 8 日期时间支持
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 禁用时间戳

    /**
     * 获取用户消息列表，支持分页和筛选
     */
    public void queryUserMessages(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        String title = req.getParameter("title");
        Integer type = Utils.isEmpty(req.getParameter("type")) ? null : Integer.parseInt(req.getParameter("type"));
        int page = Integer.parseInt(req.getParameter("page"));
        int pageSize = Integer.parseInt(req.getParameter("pageSize"));

        System.out.println("Received parameters: page=" + page + ", pageSize=" + pageSize + ", type=" + type + ", title=" + title);
            // 调用业务层查询方法
        Map<String, Object> result = (Map<String, Object>) biz.queryUserMessages(userId, type, page, pageSize);

            // 获取未读消息数量
        result.put("unreadCount", biz.getUnreadCount(userId));
            // 返回成功响应
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }

    /**
     * 标记消息为已读
     */
    public Result markMessageAsRead(HttpServletRequest req, HttpServletResponse resp) {
        // 获取请求参数
        String messageIdStr = req.getParameter("messageId");

        // 参数为空时进行处理
        if (Utils.isEmpty(messageIdStr)) {
            return new Result(0, "标记失败：messageId不能为空", null);  // 返回失败状态码0
        }

        // 将消息ID转换为整数
        int messageId;
        try {
            messageId = Integer.parseInt(messageIdStr);
        } catch (NumberFormatException e) {
            return new Result(0, "标记失败：无效的messageId", null);  // 无效的ID
        }

        int userId = SessionUtils.getCurrentUserId(req.getSession());

        // 执行标记操作
        boolean success = biz.markMessageAsRead(messageId, userId);

        // 根据标记操作的结果返回不同的响应
        if (success) {
            return new Result(1, "标记成功", null);  // 标记成功
        } else {
            return new Result(0, "标记失败：无法标记此消息", null);  // 标记失败，给出失败原因
        }
    }


    /**
     * 标记多条消息为已读
     */
    public Result markAllMessagesAsRead(HttpServletRequest req, HttpServletResponse resp) {
        // 获取请求参数
        String idsParam = req.getParameter("messageIds");

        // 参数为空时进行处理
        if (Utils.isEmpty(idsParam)) {
            return new Result(0, "标记失败：messageIds不能为空", null);  // 返回失败状态码0
        }

        // 将字符串形式的ID列表转换为整数列表
        List<Integer> messageIds;
        try {
            messageIds = Arrays.stream(idsParam.split(","))
                    .map(Integer::parseInt)
                    .collect(Collectors.toList());
        } catch (NumberFormatException e) {
            return new Result(0, "标记失败：messageIds格式无效", null);  // 无效的ID格式
        }

        int userId = SessionUtils.getCurrentUserId(req.getSession());
        boolean allSuccess = true;

        // 批量标记为已读
        for (int messageId : messageIds) {
            if (!biz.markMessageAsRead(messageId, userId)) {
                allSuccess = false;
            }
        }

        // 根据批量标记操作的结果返回不同的响应
        if (allSuccess) {
            return new Result(1, "所有消息已标记为已读", null);  // 批量标记成功
        } else {
            return new Result(0, "部分消息标记失败", null);  // 批量标记失败
        }
    }


    /**
     * 获取未读消息数量
     */
    public void getUnreadCount(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int userId = SessionUtils.getCurrentUserId(req.getSession());

        int unreadCount = biz.getUnreadCount(userId);

        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), Map.of("unreadCount", unreadCount));
    }
}


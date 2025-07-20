package com.cmp.servlet;

import com.cmp.biz.MessageBiz;
import com.cmp.entity.Message;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/messages/*")
public class MessageServlet extends BaseServlet {

    private final MessageBiz biz = new MessageBiz();

    public void save(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 获取管理员 ID
        int adminId = SessionUtils.getCurrentAdminId(req.getSession());

        // 1. 用 Map 读取完整 JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> jsonMap = mapper.readValue(req.getInputStream(), Map.class);

        // 2. 构造 Message 对象（手动赋值）
        Message msg = new Message();
        msg.setTitle((String) jsonMap.get("title"));
        msg.setContent((String) jsonMap.get("content"));
        msg.setType((Integer) jsonMap.get("type")); // 前端传数字
        msg.setSenderId(adminId);

        // 3. 如果是通知，取 receiverIds 列表
        List<Integer> receiverIds = new ArrayList<>();
        if (msg.getType() == 1 && jsonMap.get("receiverIds") != null) {
            receiverIds = (List<Integer>) jsonMap.get("receiverIds");
        }

        // 4. 调用业务逻辑
        new MessageBiz().save(msg, receiverIds, adminId);

        // 5. 返回成功响应
        resp.getWriter().write("{\"success\": true}");
    }
    public void query(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String title = req.getParameter("title");
        String typeStr = req.getParameter("type"); // 原始类型为 String
        String startDate = req.getParameter("startDate");
        String endDate = req.getParameter("endDate");
        int page = Integer.parseInt(req.getParameter("page"));
        int pageSize = Integer.parseInt(req.getParameter("pageSize"));

        Integer type = null; // 默认 type 为 null

        // 判断 type 是否为 'ALL'
        if (typeStr != null && !"ALL".equals(typeStr)) {
            try {
                // 如果 type 是 '0' 或 '1'，将其转换为 Integer
                type = Integer.parseInt(typeStr);  // 转为 int 类型，确保和数据库一致
            } catch (NumberFormatException e) {
                // 如果转换失败，可以选择忽略或者抛出异常，视业务需求而定
                // 你也可以给 type 设置默认值，例如: type = 0;
                e.printStackTrace();
            }
        }
        // 调用业务层
        List<Message> messages = biz.findByPage(title, type, startDate, endDate, page, pageSize);
        int total = biz.count(title, type, startDate, endDate);

        // 用 Map 封装返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", messages); // 前端拿这个 data 就是消息数组
        result.put("total", total);   // 总条数

        // 返回 JSON
        ObjectMapper mapper = new ObjectMapper();
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }



}


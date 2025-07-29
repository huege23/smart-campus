package com.cmp.servlet;

import com.cmp.biz.MessageBiz;
import com.cmp.entity.Message;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/admin/messages/*")
public class MessageServlet extends BaseServlet {

    private final MessageBiz biz = new MessageBiz();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule()) // 添加 Java 8 日期时间支持
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 禁用时间戳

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

        // 如果是通知，取 receiverIds 列表
        List<Integer> receiverIds = new ArrayList<>();
        if (msg.getType() == 1 && jsonMap.get("receiverIds") != null) {
            receiverIds = (List<Integer>) jsonMap.get("receiverIds");
        }
        // 如果是公告，则所有已注册用户都放到receiverIds列表中
        // 如果是公告，则所有已注册用户都放到receiverIds列表中
        if (msg.getType() == 0) {
            receiverIds = biz.getAllRegisteredUserIds();  // 通过业务层获取所有已注册用户的ID
        }



        // 4. 调用业务逻辑
        new MessageBiz().save(msg, receiverIds, adminId);

        // 5. 返回成功响应
        resp.getWriter().write("{\"success\": true}");
    }
    public void query(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String title = req.getParameter("title");
        String typeStr = req.getParameter("type");
        String startDate = req.getParameter("startDate");
        String endDate = req.getParameter("endDate");
        int page = Integer.parseInt(req.getParameter("page"));
        int pageSize = Integer.parseInt(req.getParameter("pageSize"));

        // 打印参数值
//        System.out.printf("Params: title=%s, type=%s, startDate=%s, endDate=%s, page=%d, pageSize=%d%n",
//                title, typeStr, startDate, endDate, page, pageSize);

        Integer type = null;
        if ("ALL".equals(typeStr)) {
            type = -1; // -1 表示查询所有类型
        } else if (typeStr != null) {
            try {
                type = Integer.parseInt(typeStr);
            } catch (NumberFormatException e) {
                e.printStackTrace();
            }
        }

        try {
            // 调用业务层查询方法
            Map<String, Object> result = (Map<String, Object>) biz.findByPage(title, type, startDate, endDate, page, pageSize);

            // 返回成功响应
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

    // 撤回单个消息
    public Object revoke(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 获取消息 ID
        String idStr = req.getParameter("id");
        Integer id = Integer.parseInt(idStr);
        System.out.println(id);

        try {
            biz.revokeMessage(id);
            return new Result(1, "消息撤回成功", null);  // 成功返回
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "消息撤回失败", null);  // 出错时返回失败信息
        }
    }

    // 批量删除消息
    public Object deleteBatch(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 获取消息 ID 列表
        String[] ids = req.getParameterValues("ids");
        List<Integer> idList = List.of(ids).stream().map(Integer::parseInt).collect(Collectors.toList());
            // 调用业务层删除消息
        try {
            biz.deleteMessages(idList);
            return new Result(1, "批量删除成功", null);  // 成功返回
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "批量删除失败", null);  // 出错时返回失败信息
        }
    }





}


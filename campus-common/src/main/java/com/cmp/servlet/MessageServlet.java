//package com.cmp.servlet;
//
//import com.cmp.biz.MessageBiz;
//import com.cmp.entity.Message;
//import com.fasterxml.jackson.databind.ObjectMapper;
//import jakarta.servlet.annotation.WebServlet;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//
//import java.io.IOException;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
//@WebServlet("/admin/messages/*")
//public class MessageServlet extends BaseServlet {
//
//    private final MessageBiz biz = new MessageBiz();
//
//    public void save(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        Message msg = new ObjectMapper().readValue(req.getInputStream(), Message.class);
//
//        // 假设从 session 中取管理员 ID
//        Integer adminId = (Integer) req.getSession().getAttribute("userId");
//        msg.setSenderId(adminId); // 默认1号管理员
//
//        // 如果是通知，还需提取 receiverIds
//        List<Integer> receiverIds = new ArrayList<>();
//        if (msg.getType() == 1) {
//            Map<String, Object> map = new ObjectMapper().readValue(req.getInputStream(), Map.class);
//            receiverIds = (List<Integer>) map.get("receiverIds");
//        }
//
//        biz.save(msg, receiverIds);
//        resp.getWriter().write("{\"success\": true}");
//    }
//}
//

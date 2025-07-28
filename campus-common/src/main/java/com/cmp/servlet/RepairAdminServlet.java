package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.util.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/repairs/*")
public class RepairAdminServlet extends BaseServlet {
    private final RepairBiz biz = new RepairBiz();
    private final ObjectMapper mapper = new ObjectMapper();

    // GET /admin/repairs/list → 管理员查询报修单
    public void list(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 获取请求参数
        int page = Integer.parseInt(req.getParameter("page"));
        int rows = Integer.parseInt(req.getParameter("rows"));
        Integer statusId = Utils.isEmpty(req.getParameter("statusId")) ? null : Integer.parseInt(req.getParameter("statusId"));
        Integer typeId = Utils.isEmpty(req.getParameter("typeId")) ? null : Integer.parseInt(req.getParameter("typeId"));
        Integer campus = Utils.isEmpty(req.getParameter("campus")) ? null : Integer.parseInt(req.getParameter("campus"));
        String keyword = req.getParameter("keyword");
        String location = req.getParameter("location");
        String status = req.getParameter("status");

        Map<String, Object> result = biz.listByAdmin(page, rows, statusId, typeId, campus, keyword);
        sendJsonResponse(resp, result);
    }

    // 获取在职维修人员
    public void getAvailableStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Map<String, Object>> staffList = biz.getAvailableStaff();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", staffList);
        sendJsonResponse(resp, result);
    }

    // 指派维修人员
    public void assignStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> params = parseRequestBody(req);
            int repairId = (Integer) params.get("repairId");
            int staffId = (Integer) params.get("staffId");

            System.out.println("Received repairId: " + repairId + ", staffId: " + staffId);
            biz.assignStaff(repairId, staffId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 1);
            result.put("msg", "指派成功");
            sendJsonResponse(resp, result);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    // 更新报修单状态
    public void updateStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> params = parseRequestBody(req);
            int repairId = (Integer) params.get("repairId");
            int statusId = (Integer) params.get("statusId");

            biz.updateStatus(repairId, statusId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 1);
            result.put("msg", "状态更新成功");
            sendJsonResponse(resp, result);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    // 重新指派维修人员
    public void reassignStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> params = parseRequestBody(req);
            int repairId = (Integer) params.get("repairId");
            int staffId = (Integer) params.get("staffId");

            biz.reassignStaff(repairId, staffId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 1);
            result.put("msg", "重新指派成功");
            sendJsonResponse(resp, result);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    // 设置为待处理
    public void setToPending(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> params = parseRequestBody(req);
            int repairId = (Integer) params.get("repairId");

            biz.setToPending(repairId);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 1);
            result.put("msg", "设置为待处理成功");
            sendJsonResponse(resp, result);
        } catch (Exception e) {
            handleError(resp, e);
        }
    }

    // 公共方法：解析请求体为Map
    private Map<String, Object> parseRequestBody(HttpServletRequest req) throws IOException {
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = req.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        return mapper.readValue(sb.toString(), Map.class);
    }

    // 公共方法：发送JSON响应
    private void sendJsonResponse(HttpServletResponse resp, Object data) throws IOException {
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), data);
    }

    // 公共方法：错误处理
    private void handleError(HttpServletResponse resp, Exception e) throws IOException {
        e.printStackTrace();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 0);
        result.put("msg", "业务繁忙，请联系客服！");
        sendJsonResponse(resp, result);
    }

    /** GET  /admin/repairs/detail */
    public void detail(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int reqId = Integer.parseInt(req.getParameter("id"));
        Map<String,Object> result = biz.detail(reqId);
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }
}
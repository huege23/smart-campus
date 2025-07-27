package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.util.Utils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/repairs/*")
public class RepairAdminServlet extends BaseServlet {
    private final RepairBiz biz = new RepairBiz();

    // GET /admin/repairs/list → 管理员查询报修单
    public void list(HttpServletRequest req, HttpServletResponse resp) throws IOException, IOException {
        // 获取请求参数
        int page = Integer.parseInt(req.getParameter("page"));
        int rows = Integer.parseInt(req.getParameter("rows"));
        int statusId = Integer.parseInt(req.getParameter("statusId"));  // 状态: 0, 1, 2, 3
        Integer typeId = Utils.isEmpty(req.getParameter("typeId")) ? null : Integer.parseInt(req.getParameter("typeId"));
        Integer campus = Utils.isEmpty(req.getParameter("campus")) ? null : Integer.parseInt(req.getParameter("campus"));
        String keyword = req.getParameter("keyword");

        Map<String, Object> result = biz.listByAdmin(page, rows, statusId, typeId, campus, keyword);

        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }


    // 获取在职维修人员
    public void getAvailableStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<Map<String, Object>> staffList = biz.getAvailableStaff();
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", staffList);
        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }

    // 指派维修人员
    public void assignStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int repairId = Integer.parseInt(req.getParameter("repairId"));
        int staffId = Integer.parseInt(req.getParameter("staffId"));
        biz.assignStaff(repairId, staffId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("msg", "指派成功");
        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }

    // 更新报修单状态
    public void updateStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int repairId = Integer.parseInt(req.getParameter("repairId"));
        int statusId = Integer.parseInt(req.getParameter("statusId"));
        biz.updateStatus(repairId, statusId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("msg", "状态更新成功");
        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }

    // 重新指派维修人员
    public void reassignStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int repairId = Integer.parseInt(req.getParameter("repairId"));
        int staffId = Integer.parseInt(req.getParameter("staffId"));
        biz.reassignStaff(repairId, staffId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("msg", "重新指派成功");
        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }

    // 设置为待处理
    public void setToPending(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int repairId = Integer.parseInt(req.getParameter("repairId"));
        biz.setToPending(repairId);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("msg", "设置为待处理成功");
        resp.setContentType("application/json;charset=utf-8");
        new ObjectMapper().writeValue(resp.getWriter(), result);
    }

}


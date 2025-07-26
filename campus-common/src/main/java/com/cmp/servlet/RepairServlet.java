// RepairServlet.java
package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.entity.RepairType;
import com.cmp.util.SessionUtils;
import com.cmp.vo.RepairRequestVO;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/user/repairs/*")
public class RepairServlet extends BaseServlet {
    private final RepairBiz biz = new RepairBiz();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())                 // 支持 Java 8 时间
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // 禁用时间戳

    // GET /user/repair/types → 拉取所有报修类型
    public void types(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        List<RepairType> list = biz.listTypes();
        Map<String,Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", list);
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }

    // POST /user/repair/save → 保存报修单
    @SuppressWarnings("unchecked")
    public void save(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 1. 读取并解析前端 JSON
        Map<String,Object> jsonMap = mapper.readValue(req.getInputStream(), Map.class);

        // 2. 构造 VO 对象，并手动赋值
        RepairRequestVO vo = new RepairRequestVO();
        vo.setCampus((Integer) jsonMap.get("campus"));                  // 校区
        vo.setLocationDesc((String) jsonMap.get("locationDesc"));       // 详细地址
        vo.setTypeId((Integer) jsonMap.get("typeId"));                  // 类型id
        vo.setDescription((String) jsonMap.get("description"));         // 报修问题描述
        vo.setContactName((String) jsonMap.get("contactName"));         // 联系人名字
        vo.setContactPhone((String) jsonMap.get("contactPhone"));       // 联系电话
        vo.setImageUrls((List<String>) jsonMap.get("imageUrls"));       // 图片路径（List集合）

        // 3. 从 Session 取 userId 并注入
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        System.out.println(userId);

        vo.setUserId(userId);
        // 4. 调用业务层保存
        biz.save(vo);

        // 5. 返回成功响应（与 MessageServlet 一致）
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), new Result(1, "报修提交成功"));
    }


    /** GET  /user/repairs/list */
    public void list(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int page = Integer.parseInt(req.getParameter("page"));
        int rows = Integer.parseInt(req.getParameter("rows"));
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        Map<String,Object> result = biz.listByUser(userId, page, rows);
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }

    /** GET  /user/repairs/detail */
    public void detail(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int reqId = Integer.parseInt(req.getParameter("id"));
        Map<String,Object> result = biz.detail(reqId);
        resp.setContentType("application/json;charset=utf-8");
        mapper.writeValue(resp.getWriter(), result);
    }
}

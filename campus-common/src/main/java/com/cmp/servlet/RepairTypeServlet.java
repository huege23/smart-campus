package com.cmp.servlet;

import com.cmp.biz.RepairTypeBiz;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Map;

@WebServlet("/admin/type/*")
public class RepairTypeServlet extends BaseServlet {
    private final RepairTypeBiz biz = new RepairTypeBiz();
    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    public void list(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int page = Integer.parseInt(req.getParameter("page"));
        int size = Integer.parseInt(req.getParameter("size"));
        String name = req.getParameter("name");
        Map<String, Object> result = biz.queryByPage(name == null ? "" : name, page, size);
        mapper.writeValue(resp.getWriter(), new Result(1, result));
    }

    public void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        String name = (String) json.get("name");
        String description = (String) json.get("description");

        if (name == null || name.trim().isEmpty() || name.length() > 10) {
            mapper.writeValue(resp.getWriter(), new Result(0, "类型名称不能为空且不超过10个字"));
            return;
        }
        if (description != null && description.length() > 30) {
            mapper.writeValue(resp.getWriter(), new Result(0, "描述不能超过30个字"));
            return;
        }

        boolean ok = biz.add(name.trim(), description == null ? "" : description.trim());
        mapper.writeValue(resp.getWriter(), new Result(ok ? 1 : 0, ok ? "新增成功" : "新增失败"));
    }

    public void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        Integer id = (Integer) json.get("id");
        String name = (String) json.get("name");
        String description = (String) json.get("description");

        if (id == null || name == null || name.trim().isEmpty() || name.length() > 10) {
            mapper.writeValue(resp.getWriter(), new Result(0, "参数错误：id不能为空且名称不超过10字"));
            return;
        }
        if (description != null && description.length() > 30) {
            mapper.writeValue(resp.getWriter(), new Result(0, "描述不能超过30个字"));
            return;
        }

        boolean ok = biz.update(id, name.trim(), description == null ? "" : description.trim());
        mapper.writeValue(resp.getWriter(), new Result(ok ? 1 : 0, ok ? "更新成功" : "更新失败"));
    }

    public void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        Integer id = (Integer) json.get("id");
        if (id == null) {
            mapper.writeValue(resp.getWriter(), new Result(0, "参数错误：id不能为空"));
            return;
        }
        boolean ok = biz.delete(id);
        if (ok) {
            mapper.writeValue(resp.getWriter(), new Result(1, "删除成功"));
        } else {
            mapper.writeValue(resp.getWriter(), new Result(0, "存在关联报修单，禁止删除"));
        }
    }
}
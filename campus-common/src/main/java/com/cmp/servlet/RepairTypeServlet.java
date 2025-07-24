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
        Map<String, Object> map = gson.fromJson(req.getReader(), Map.class);
        String name = (String) map.get("name");
        String description = (String) map.get("description");

        if (name == null || name.trim().isEmpty() || name.length() > 10) {
            gson.toJson(new Result(0, "类型名称不能为空且不超过10个字"), resp.getWriter());
            return;
        }

        if (description != null && description.length() > 30) {
            gson.toJson(new Result(0, "描述不能超过30个字"), resp.getWriter());
            return;
        }

        boolean ok = biz.add(name.trim(), description == null ? "" : description.trim());
        gson.toJson(new Result(ok ? 1 : 0, ok ? "新增成功" : "新增失败"), resp.getWriter());
    }



    public void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> map = gson.fromJson(req.getReader(), Map.class);
        Double idRaw = (Double) map.get("id");
        String name = (String) map.get("name");
        String description = (String) map.get("description");

        if (idRaw == null || name == null || name.trim().isEmpty() || name.length() > 10) {
            gson.toJson(new Result(0, "参数错误：id不能为空且类型名称不超过10字"), resp.getWriter());
            return;
        }

        if (description != null && description.length() > 30) {
            gson.toJson(new Result(0, "描述不能超过30个字"), resp.getWriter());
            return;
        }

        int id = idRaw.intValue();
        boolean ok = biz.update(id, name, description);
        gson.toJson(new Result(ok ? 1 : 0, ok ? "更新成功" : "更新失败"), resp.getWriter());
    }


    public void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 从 JSON 请求体中读取 id
        Map<String, Object> map = gson.fromJson(req.getReader(), Map.class);
        Double idRaw = (Double) map.get("id"); // Gson 解析数字为 Double
        if (idRaw == null) {
            gson.toJson(new Result(0, "参数错误：id不能为空"), resp.getWriter());
            return;
        }
        int id = idRaw.intValue();

        boolean ok = biz.delete(id);
        if (!ok) {
            gson.toJson(new Result(0, "存在关联报修单，禁止删除"), resp.getWriter());
        } else {
            gson.toJson(new Result(1, "删除成功"), resp.getWriter());
        }
    }
}


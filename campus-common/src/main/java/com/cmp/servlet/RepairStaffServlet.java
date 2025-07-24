package com.cmp.servlet;


import com.cmp.biz.RepairStaffBiz;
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

@WebServlet("/admin/staff/*")
public class RepairStaffServlet extends BaseServlet {
    private final RepairStaffBiz biz = new RepairStaffBiz();

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .setDateFormat(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"));

    public void list(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int page = Integer.parseInt(req.getParameter("page"));
        int size = Integer.parseInt(req.getParameter("size"));
        String name = req.getParameter("name");
        String status = req.getParameter("status");
        Map<String, Object> result = biz.queryByPage(name == null ? "" : name, status, page, size);
        mapper.writeValue(resp.getWriter(), new Result(1, result));
    }

    public void add(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        String name = (String) json.get("name");
        String contact = (String) json.get("contact");
        boolean ok = biz.add(name, contact);
        mapper.writeValue(resp.getWriter(), new Result(ok ? 1 : 0));
    }

    public void update(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        int id = (Integer) json.get("id");
        String name = (String) json.get("name");
        String contact = (String) json.get("contact");
        String status = (String) json.get("status");
        boolean ok = biz.update(id, name, contact, status);
        mapper.writeValue(resp.getWriter(), new Result(ok ? 1 : 0));
    }

    public void delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> json = mapper.readValue(req.getInputStream(), Map.class);
        int id = (Integer) json.get("id");
        boolean ok = biz.delete(id);
        mapper.writeValue(resp.getWriter(), new Result(ok ? 1 : 0));
    }
}

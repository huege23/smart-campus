package com.cmp.servlet;

import com.cmp.biz.GoodsBiz;
import com.cmp.biz.MessageBiz;
import com.cmp.entity.Message;
import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/goodslist/*")
public class AdminGoodsServlet extends BaseServlet {
    public Object query(HttpServletRequest req, HttpServletResponse resp) throws ParseException {
        DBHelper db = new DBHelper();
        StringBuilder sql = new StringBuilder()
                .append("SELECT g.id, g.title, g.status, g.images, g.audit_status, ")
                .append("g.description, g.seller_id, u.user_code, CONCAT('¥', FORMAT(g.price, 2)) AS price, ")
                .append("CONCAT(c.pname, '-', c.cname) AS category, DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS time ")
                .append("FROM goods g JOIN user u ON g.seller_id = u.id JOIN ")
                .append("trade_category c ON g.category_id = c.id WHERE c.status = 1");

        List<Object> params = new ArrayList<>();

        int ipage = Integer.parseInt(req.getParameter("currentPage"));
        int irow = Integer.parseInt(req.getParameter("pageSize"));
        int begin = (ipage - 1) * irow;

        String title = req.getParameter("title");
        String user_code = req.getParameter("user_code");
        String audit_status = req.getParameter("value");
        String minPrice = req.getParameter("minPrice");
        String maxPrice = req.getParameter("maxPrice");

        if(!Utils.isEmpty(title)) {sql.append(" AND g.title LIKE CONCAT('%', ?, '%')");params.add(title);}
        if(!Utils.isEmpty(user_code)) {sql.append(" AND u.user_code LIKE CONCAT('%', ?, '%')");params.add(user_code);}
        if(!Utils.isEmpty(audit_status)) {sql.append(" AND g.audit_status = ?");params.add(Integer.parseInt(audit_status));}
        if(!Utils.isEmpty(minPrice) && !Utils.isEmpty(maxPrice)) {
            sql.append(" AND g.price BETWEEN ? AND ?");
            params.add(Double.parseDouble(minPrice));
            params.add(Double.parseDouble(maxPrice));
        }

        int total = db.count1(sql.toString(), params.toArray());
        sql.append(" LIMIT ?, ?");
        params.add(begin);
        params.add(irow);
        List<?> data = db.query(sql.toString(), params.toArray());
        return Map.of("total", total, "data", data);
    }

    public Result audit(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        //审核这里type 中 1 表示通知默认的，id 表示商品id，这里需要message表和goods表
        int adminId = SessionUtils.getCurrentAdminId(req.getSession());
        System.out.println("adminId" + adminId);
        // 1. 用 Map 读取完整 JSON
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> jsonMap = mapper.readValue(req.getInputStream(), Map.class);
        // 2. 构造 Message 对象（手动赋值）
        Message msg = new Message();
        msg.setTitle((String) jsonMap.get("title"));//审核通过或者审核拒绝
        msg.setContent((String) jsonMap.get("content"));
        msg.setType((Integer) 1);
        msg.setSenderId(adminId);
        // 通知，取 receiverIds 列表
        List<Integer> receiverIds = new ArrayList<>();
        if (jsonMap.get("receiverIds") != null) {
            receiverIds = (List<Integer>) jsonMap.get("receiverIds");
        }
        // 4. 调用业务逻辑
        new MessageBiz().save(msg, receiverIds, adminId);

        List<Integer> ids = (List<Integer>) jsonMap.get("ids");
        Integer auditStatus = (Integer) jsonMap.get("audit_status");
        new GoodsBiz().audit(ids, auditStatus);
        // 5. 返回成功响应
        return new Result(1, "审核已发送", null);
    }

    public Result withdraw(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> jsonMap = mapper.readValue(req.getInputStream(), Map.class);
        Integer id = (Integer)jsonMap.get("id");
//        new MessageBiz().revokeMessage(id);
        new GoodsBiz().withdraw(id);
        return new Result(1, "审核撤回成功", null);
    }

}
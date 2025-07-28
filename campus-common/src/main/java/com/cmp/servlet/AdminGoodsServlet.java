package com.cmp.servlet;

import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/goodslist/*")
public class AdminGoodsServlet extends BaseServlet {
    public Object query(HttpServletRequest req, HttpServletResponse resp) throws ParseException {
        DBHelper db = new DBHelper();
        StringBuilder sql = new StringBuilder()
                .append("SELECT g.id, g.title, g.status, g.images, g.audit_status, ")
                .append("g.description, u.user_code, CONCAT('¥', FORMAT(g.price, 2)) AS price, ")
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
}
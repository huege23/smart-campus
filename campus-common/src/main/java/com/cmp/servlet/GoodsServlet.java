package com.cmp.servlet;

import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

@WebServlet("/user/goodslist/*")
public class GoodsServlet extends BaseServlet{
    public Object query(HttpServletRequest req, HttpServletResponse resp) throws ParseException {
        DBHelper db = new DBHelper();
        // 执行SQL查询，获取结果集
        StringBuilder sql = new StringBuilder()
                .append("SELECT g.id, g.title, g.description, CONCAT('¥', FORMAT(g.price, 2)) AS price, ")
                .append("g.images, g.status, ")
                .append("g.view_count, DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS time, ")
                .append("c.cname, u.name, COALESCE(u.avatar, '\uD83D\uDC64') AS head ")
                .append("FROM goods g ")
                .append("JOIN user u ON g.seller_id = u.id ")
                .append("JOIN trade_category c ON g.category_id = c.id ")
                .append("where 1=1 ");
        List<Object> params = new ArrayList<>();
        String id = req.getParameter("id");
        String status = req.getParameter("status");
        String title = req.getParameter("title");
        String startTime = req.getParameter("startTime");
        String endTime = req.getParameter("endTime");
        String type = req.getParameter("type");
        if(!Utils.isEmpty(id)){sql.append(" and g.category_id = ?");params.add(id);}
        if(!Utils.isEmpty(status)){sql.append(" and g.status = ?");params.add(status);}
        if(!Utils.isEmpty(title)){sql.append(" and g.title like concat('%',?,'%')");params.add(title);}
        if(!Utils.isEmpty(startTime)&&!Utils.isEmpty(endTime)){
            sql.append("AND g.updated_at BETWEEN ? AND ? ");
            params.add(startTime);
            params.add(endTime);
        }
        if ("new".equals(type)) {
            sql.append(" ORDER BY g.updated_at DESC"); // 最新排序（按更新时间倒序）
        } else if ("hot".equals(type)) {
            sql.append(" ORDER BY g.view_count DESC"); // 最热排序（按浏览量倒序）
        }

        List<Map<String, Object>> dbResults = db.query(sql.toString(),params.toArray());
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> dbRow : dbResults) {
            Map<String, Object> item = new HashMap<>();
            String imagesStr = (String) dbRow.get("images");
            String[] imageArray = imagesStr.split(",");
            List<String> fullPaths = new ArrayList<>();
            for (String path : imageArray) {
                fullPaths.add("../.." + path.trim());
            }
            item.put("images", fullPaths);
            item.put("title", dbRow.get("title"));
            item.put("content", dbRow.get("description"));
            item.put("time", dbRow.get("time").toString()); // 格式化日期
            item.put("price", dbRow.get("price"));
            item.put("head", dbRow.get("head")); // 用户头像
            item.put("name", dbRow.get("name")); // 用户名
            item.put("view", dbRow.get("view_count"));
            item.put("status", dbRow.get("status"));
            resultList.add(item);
        }
        return Map.of("data",resultList);
    }
}

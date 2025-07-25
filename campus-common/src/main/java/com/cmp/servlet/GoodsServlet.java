package com.cmp.servlet;

import com.cmp.util.DBHelper;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.*;

@WebServlet("/user/goodslist/*")
public class GoodsServlet extends BaseServlet{
    public Object query(HttpServletRequest req, HttpServletResponse resp)  {
        List<Map<String, Object>> resultList = new ArrayList<>();
        DBHelper db = new DBHelper();
        // 执行SQL查询，获取结果集
        String sql = "SELECT g.id,g.title,g.description AS content,CONCAT('¥', FORMAT(g.price, 2)) AS price" +
                " g.images,CASE WHEN g.status = 0 THEN '已售出' WHEN g.status = 1 THEN '出售中' END AS status_text,g.view_count,DATE_FORMAT(g.created_at, '%Y-%m-%d') AS time," +
                " c.name AS category_name,u.username AS name,COALESCE(u.avatar, '\uD83D\uDC64') AS head" +
                "FROM goods g JOIN user u ON g.seller_id = u.id JOIN trade_category c ON g.category_id = c.id" +
                "ORDER BY g.created_at DESC;";
        List<Map<String, Object>> dbResults = db.query(sql);

        for (Map<String, Object> dbRow : dbResults) {
            Map<String, Object> item = new HashMap<>();
            String imagesStr = (String) dbRow.get("images");
            String[] imageArray = imagesStr.split(",");
            List<String> images = Arrays.asList(imageArray);

            item.put("images", images);
            item.put("title", dbRow.get("title"));
            item.put("content", dbRow.get("content"));
            item.put("time", dbRow.get("time").toString()); // 格式化日期
            item.put("price", "¥" + dbRow.get("price"));
            item.put("head", dbRow.get("head")); // 用户头像
            item.put("name", dbRow.get("name")); // 用户名

            resultList.add(item);
        }

        return resultList;
    }
}

package com.cmp.servlet;

import com.cmp.biz.GoodsBiz;
import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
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
        int viewer_id = SessionUtils.getCurrentUserId(req.getSession());
        StringBuilder sql = new StringBuilder()
                .append("SELECT g.id, g.title, g.description, CONCAT('¥', FORMAT(g.price, 2)) AS price, ")
                .append("g.images, g.status, ")
                .append("g.view_count, DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS time, ")
                .append("c.cname, u.id AS user_id, u.name, COALESCE(u.avatar, '../../images/profile.png') AS head, ")
                .append("(SELECT cf.is_favorite FROM comment_favorite cf WHERE cf.goods_id = g.id AND cf.commenter_id = ? LIMIT 1) AS is_favorite ")
                .append("FROM goods g ")
                .append("JOIN user u ON g.seller_id = u.id ")
                .append("JOIN trade_category c ON g.category_id = c.id ")
                .append("where g.status!=2 ");
        List<Object> params = new ArrayList<>();
        params.add(viewer_id);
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
                String trimmedPath = path.trim();
                if (!trimmedPath.startsWith("../..")) {
                    trimmedPath = "../.." + trimmedPath;
                }
                fullPaths.add(trimmedPath);
            }
            Integer goodsId = (Integer) dbRow.get("id");  // 获取商品ID
            List<Map<String, Object>> comments = getComments(goodsId);
            item.put("id", dbRow.get("id"));
            item.put("comments", comments);
            item.put("user_id", dbRow.get("user_id"));
            item.put("images", fullPaths);
            item.put("title", dbRow.get("title"));
            item.put("content", dbRow.get("description"));
            item.put("time", dbRow.get("time").toString()); // 格式化日期
            item.put("price", dbRow.get("price"));
            item.put("head", dbRow.get("head")); // 用户头像
            item.put("name", dbRow.get("name")); // 用户名
            item.put("view_count", dbRow.get("view_count"));
            item.put("status", dbRow.get("status"));
            item.put("is_favorite",dbRow.get("is_favorite"));
            resultList.add(item);
        }
        return Map.of("data",resultList);
    }
    // List<Map<String,Object>> doParent已经在TradeServelt中定义
    // 根据对应个大类获取对应小类
    public List<Map<String,Object>> findCname(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String pnames = req.getParameter("pname");
        String sql = "select cname from trade_category where pname =?";
        return db.query(sql, pnames);
    }
    //获取cname下面对应的id
    public Map<String,Object> findId(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String cname = req.getParameter("cname");
        String sql = "select id from trade_category where cname =?";
        return db.querySingle(sql, cname);//查询单条记录，返回 Map<String, Object>
    }

    public Result release(HttpServletRequest req, HttpServletResponse resp) {
        try {
            int seller_id = SessionUtils.getCurrentUserId(req.getSession());
            String title = req.getParameter("title");
            String description = req.getParameter("description");
            String price = req.getParameter("price");
            String category_id = req.getParameter("category_id");
            String imagesStr = req.getParameter("imageUrls"); // "path1.jpg,path2.jpg"
            new GoodsBiz().release(title, description, price, Integer.parseInt(category_id), seller_id, imagesStr);
            return new Result(1, "发布成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "发布失败: " + e.getMessage(), null);
        }
    }

//    public Result favorite(HttpServletRequest req, HttpServletResponse resp){
//        DBHelper db = new DBHelper();
//        int viewer_id = SessionUtils.getCurrentUserId(req.getSession());
//        String goods_id = req.getParameter("goods_id");
//        String status = req.getParameter("status");
//        String user_id = req.getParameter("user_id");
//        if (!"0".equals(status) && !"1".equals(status)) {
//            return new Result(0, "参数错误", null);
//        }
//        String checkSql = "SELECT * FROM comment_favorite WHERE goods_id=? and commenter_id=?";
//        int count = db.count1(checkSql, goods_id, viewer_id);
//
//        if (count > 0) {
//            // 更新现有记录
//            String sql = "UPDATE comment_favorite SET is_favorite=? WHERE goods_id=? and commenter_id=?";
//            db.update(sql, status, goods_id, String.valueOf(viewer_id));
//        } else if ("1".equals(status)) {
//            // 插入新收藏记录
//            String sql = "INSERT INTO comment_favorite (goods_id, receiver_id, commenter_id, is_favorite) VALUES (?, ?, ?, ?)";
//            db.update(sql, goods_id, user_id, String.valueOf(viewer_id), status);
//        }
//        return new Result(1, "修改成功", null);
//    }


    public Map<String,Object> getUser(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int code = SessionUtils.getCurrentUserId(req.getSession());
        String fd = req.getParameter("id");
        String sql = "select name,class_name,email,avatar,user_code from user where id= ?";
        if(!Utils.isEmpty(fd)){
            return db.querySingle(sql, fd);
        }
        return db.querySingle(sql,code);
    }

    private List<Map<String, Object>> getComments(Integer goodsId) {
        DBHelper db = new DBHelper();

        String sql = "SELECT u.name,u.avatar, DATE_FORMAT(j.judge_time, '%Y-%m-%d %H:%i:%s') AS judge_time, j.judge_content " +
                "FROM judge j JOIN user u ON j.judge_id = u.id " +
                "WHERE j.goods_id = ? ORDER BY j.judge_time DESC";
        return db.query(sql, goodsId);
    }

    public Result add(HttpServletRequest req, HttpServletResponse resp){
        DBHelper db = new DBHelper();
        String goodsId = req.getParameter("goodsId");
        String content = req.getParameter("content");
        int judgId = SessionUtils.getCurrentUserId(req.getSession());
        if(Utils.isEmpty(content)){return new Result(0, "评论内容不可为空", null);}
        String sql = "INSERT INTO judge (goods_id, judge_id, judge_content) " +
                "VALUES (?, ?, ?)";
        int rows = db.update(sql, goodsId, String.valueOf(judgId), content.trim());
        if (rows > 0) {
           return new Result(1, "评论发表成功", null);
        } else {
            return new Result(0, "评论发表失败，请重试", null);
        }
    }

    public Result isFollow(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int followerId = SessionUtils.getCurrentUserId(req.getSession());
        String followeeId = req.getParameter("user_id");
        boolean flag = new GoodsBiz().isFollowing(followerId, Integer.parseInt(followeeId));
        return new Result(1,flag);
    }

    public Result addFollow(HttpServletRequest req, HttpServletResponse resp){
        DBHelper db = new DBHelper();
        int followerId = SessionUtils.getCurrentUserId(req.getSession());
        String followeeId = req.getParameter("user_id");
        if(followerId <= 0){return new Result(0, "请先登录", null);}
        if(followerId == Integer.parseInt(followeeId)){
            return new Result(0, "不能关注自己", null);
        }
        new GoodsBiz().addFollow(followerId, Integer.parseInt(followeeId));
        return new Result(1, "关注成功！", null);
    }
    public Result removeFollow(HttpServletRequest req, HttpServletResponse resp){
        DBHelper db = new DBHelper();
        int followerId = SessionUtils.getCurrentUserId(req.getSession());
        String followeeId = req.getParameter("user_id");
        if(followerId <= 0){return new Result(0, "请先登录", null);}
        new GoodsBiz().removeFollow(followerId, Integer.parseInt(followeeId));
        return new Result(1, "取消关注成功!", null);
    }

    public List<Map<String, Object>> queryFollows(HttpServletRequest req, HttpServletResponse resp){
        DBHelper db = new DBHelper();
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        String target = req.getParameter("id");
        String sql = "SELECT u.id, u.name, u.avatar FROM user_follow uf " +
                "JOIN user u ON uf.followed_user_id = u.id WHERE uf.follower_user_id = ?";
        if(!Utils.isEmpty(target)){
            return db.query(sql, target);
        }
            return db.query(sql, userId);
    }
    public int getUsedGoodsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM goods WHERE seller_id = ? AND DATE(created_at) = CURDATE()";
        DBHelper db = new DBHelper();
        return db.count(sql, userId);
    }

//    public Result getUserById(HttpServletRequest req, HttpServletResponse resp){
//        String fd = req.getParameter("id");
//        if (Utils.isEmpty(fd)) {
//            return new Result(0, "加载用户信息失败", null);
//        }
//        String sql = "select name,class_name,email,avatar,user_code from user where id= ?";
//        DBHelper db = new DBHelper();
//        Map<String, Object> map = db.querySingle(sql, fd);
//        return new Result(1,map);
//    }

//    public List<Map<String, Object>> OthersFollows(HttpServletRequest req, HttpServletResponse resp) {
//        DBHelper db = new DBHelper();
//        String target = req.getParameter("id");
//        String sql = "SELECT u.id, u.name, u.avatar FROM user_follow uf " +
//                "JOIN user u ON uf.followed_user_id = u.id WHERE uf.follower_user_id = ?";
//        return db.query(sql, target);
//    }
}

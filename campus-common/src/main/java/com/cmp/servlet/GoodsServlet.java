package com.cmp.servlet;

import com.cmp.biz.GoodsBiz;
import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.text.ParseException;
import java.util.*;

@WebServlet("/user/goodslist/*")
public class GoodsServlet extends BaseServlet {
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
        String myId = req.getParameter("myId");
        int myid = SessionUtils.getCurrentUserId(req.getSession());
        String status = req.getParameter("status");
        String title = req.getParameter("title");
        String startTime = req.getParameter("startTime");
        String endTime = req.getParameter("endTime");
        String type = req.getParameter("type");
        if (!Utils.isEmpty(id)) {
            sql.append(" and g.category_id = ?");
            params.add(id);
        }
        if (!Utils.isEmpty(status)) {
            sql.append(" and g.status = ?");
            params.add(status);
        }
        if (!Utils.isEmpty(title)) {
            sql.append(" and g.title like concat('%',?,'%')");
            params.add(title);
        }
        if (!Utils.isEmpty(startTime) && !Utils.isEmpty(endTime)) {
            sql.append("AND g.updated_at BETWEEN ? AND ? ");
            params.add(startTime);
            params.add(endTime);
        }
        if ("new".equals(type)) {
            sql.append(" ORDER BY g.updated_at DESC"); // 最新排序（按更新时间倒序）
        } else if ("hot".equals(type)) {
            sql.append(" ORDER BY g.view_count DESC"); // 最热排序（按浏览量倒序）
        }

        List<Map<String, Object>> dbResults = db.query(sql.toString(), params.toArray());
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
            item.put("is_favorite", dbRow.get("is_favorite"));
            resultList.add(item);
        }
        return Map.of("data", resultList);
    }

    // List<Map<String,Object>> doParent已经在TradeServelt中定义
    // 根据对应个大类获取对应小类
    public List<Map<String, Object>> findCname(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String pnames = req.getParameter("pname");
        String sql = "select cname from trade_category where pname =?";
        return db.query(sql, pnames);
    }

    //获取cname下面对应的id
    public Map<String, Object> findId(HttpServletRequest req, HttpServletResponse resp) {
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


    public Map<String, Object> getUser(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int code = SessionUtils.getCurrentUserId(req.getSession());
        String fd = req.getParameter("id");
        String sql = "select id,name,class_name,email,avatar,user_code from user where id= ?";
        if (!Utils.isEmpty(fd)) {
            return db.querySingle(sql, fd);
        }
        return db.querySingle(sql, code);
    }

    private List<Map<String, Object>> getComments(Integer goodsId) {
        DBHelper db = new DBHelper();

        String sql = "SELECT u.name,u.avatar, DATE_FORMAT(j.judge_time, '%Y-%m-%d %H:%i:%s') AS judge_time, j.judge_content " +
                "FROM judge j JOIN user u ON j.judge_id = u.id " +
                "WHERE j.goods_id = ? ORDER BY j.judge_time DESC";
        return db.query(sql, goodsId);
    }

    public Result add(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String goodsId = req.getParameter("goodsId");
        String content = req.getParameter("content");
        int judgId = SessionUtils.getCurrentUserId(req.getSession());
        if (Utils.isEmpty(content)) {
            return new Result(0, "评论内容不可为空", null);
        }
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
        return new Result(1, flag);
    }

    public Result addFollow(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int followerId = SessionUtils.getCurrentUserId(req.getSession());
        String followeeId = req.getParameter("user_id");
        if (followerId <= 0) {
            return new Result(0, "请先登录", null);
        }
        if (followerId == Integer.parseInt(followeeId)) {
            return new Result(0, "不能关注自己", null);
        }
        new GoodsBiz().addFollow(followerId, Integer.parseInt(followeeId));
        return new Result(1, "关注成功！", null);
    }

    public Result removeFollow(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int followerId = SessionUtils.getCurrentUserId(req.getSession());
        String followeeId = req.getParameter("user_id");
        if (followerId <= 0) {
            return new Result(0, "请先登录", null);
        }
        new GoodsBiz().removeFollow(followerId, Integer.parseInt(followeeId));
        return new Result(1, "取消关注成功!", null);
    }

    public List<Map<String, Object>> queryFollows(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        int userId = SessionUtils.getCurrentUserId(req.getSession());
        String target = req.getParameter("userId");
        String sql = "SELECT u.id, u.name, u.avatar FROM user_follow uf " +
                "JOIN user u ON uf.followed_user_id = u.id WHERE uf.follower_user_id = ?";
        if (!Utils.isEmpty(target)) {
            return db.query(sql, target);
        }
        return db.query(sql, userId);
    }

    public int getUsedGoodsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM goods WHERE seller_id = ? AND DATE(created_at) = CURDATE()";
        DBHelper db = new DBHelper();
        return db.count(sql, userId);
    }

    /**
     * 通用商品查询方法（支持查询发布/收藏，支持查询自己/他人）
     * @param req 请求对象
     * @param queryType 查询类型："published"表示查询发布，"favorite"表示查询收藏
     * @return 查询结果
     */
    public Object queryGoods(HttpServletRequest req, HttpServletResponse resp, String queryType) {
        DBHelper db = new DBHelper();
        int currentUserId = SessionUtils.getCurrentUserId(req.getSession());
        // 获取目标用户ID
        String targetUserIdStr = req.getParameter("userId");
        int targetUserId = Utils.isEmpty(targetUserIdStr) ? currentUserId : Integer.parseInt(targetUserIdStr);
        // 构建SQL基础部分
        StringBuilder sql = new StringBuilder()
                .append("SELECT g.id, g.title, g.description, CONCAT('¥', FORMAT(g.price, 2)) AS price, ")
                .append("g.images, g.status, g.view_count, ")
                .append("DATE_FORMAT(g.updated_at, '%Y-%m-%d %H:%i:%s') AS time, ")
                .append("c.cname, u.id AS user_id, u.name, ")
                .append("COALESCE(u.avatar, '../../images/profile.png') AS head, ")
                .append("(SELECT cf.is_favorite FROM comment_favorite cf ")
                .append("WHERE cf.goods_id = g.id AND cf.commenter_id = ? LIMIT 1) AS is_favorite ")
                .append("FROM goods g ")
                .append("JOIN user u ON g.seller_id = u.id ")
                .append("JOIN trade_category c ON g.category_id = c.id ")
                .append("WHERE g.status != 2 "); // 排除未审核的商品

        List<Object> params = new ArrayList<>();
        params.add(currentUserId); // 参数1：当前登录用户（用于判断是否收藏）

        if ("published".equals(queryType)) {
            // 查询发布：商品的卖家ID = 目标用户ID
            sql.append("AND g.seller_id = ? ");
            params.add(targetUserId); // 参数2：发布者ID
        } else if ("favorite".equals(queryType)) {
            // 查询收藏：关联收藏表，收藏者ID = 目标用户ID
            // 查询收藏时，添加 is_favorite = 1 条件
            sql.append("AND EXISTS ( ")
                    .append("SELECT 1 FROM comment_favorite cf ")
                    .append("WHERE cf.goods_id = g.id ")
                    .append("AND cf.commenter_id = ? ")
                    .append("AND cf.is_favorite = 1 ")
                    .append(") ");
            params.add(targetUserId); //参数2：收藏者ID
        } else {
            return Map.of("code", 0, "msg", "无效的查询类型");
        }
        // 执行查询
        List<Map<String, Object>> dbResults = db.query(sql.toString(), params.toArray());
        List<Map<String, Object>> resultList = new ArrayList<>();
        for (Map<String, Object> dbRow : dbResults) {
            Map<String, Object> item = new HashMap<>();
            // 处理图片路径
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
            // 获取评论
            Integer goodsId = (Integer) dbRow.get("id");
            List<Map<String, Object>> comments = getComments(goodsId);
            // 封装商品信息
            item.put("id", dbRow.get("id"));
            item.put("comments", comments);
            item.put("user_id", dbRow.get("user_id"));
            item.put("images", fullPaths);
            item.put("title", dbRow.get("title"));
            item.put("content", dbRow.get("description"));
            item.put("time", dbRow.get("time").toString());
            item.put("price", dbRow.get("price"));
            item.put("head", dbRow.get("head"));
            item.put("name", dbRow.get("name"));
            item.put("view_count", dbRow.get("view_count"));
            item.put("status", dbRow.get("status"));
            item.put("is_favorite", dbRow.get("is_favorite"));
            resultList.add(item);
        }
        return Map.of("data", resultList);
    }

    public Object queryPublished(HttpServletRequest req, HttpServletResponse resp) {
        return queryGoods(req, resp, "published");
    }
    public Object favoriteItems(HttpServletRequest req, HttpServletResponse resp) {
        return queryGoods(req, resp, "favorite");
    }
}

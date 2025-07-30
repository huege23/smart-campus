package com.cmp.servlet;

import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import redis.clients.jedis.Jedis;

import java.io.IOException;
import java.io.PrintWriter;

@WebServlet("/user/goodslist/favorite")
public class FavoriteServlet extends HttpServlet {
    private FavoriteService favoriteService;

    @Override
    public void init() throws ServletException {
        // 初始化数据库和Redis连接
        DBHelper db = new DBHelper();
        Jedis jedis = new Jedis("localhost", 6379);
        favoriteService = new FavoriteService(db, jedis);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        PrintWriter out = resp.getWriter();

        try {
            // 获取请求参数
            int viewerId = SessionUtils.getCurrentUserId(req.getSession()); // 当前登录用户ID
            int goodsId = Integer.parseInt(req.getParameter("goods_id"));
            int status = Integer.parseInt(req.getParameter("status")); // 1-收藏，0-取消收藏
            int sellerId = Integer.parseInt(req.getParameter("user_id")); // 卖家ID（receiver_id）

            // 调用服务层处理
            Result result = favoriteService.toggleFavorite(viewerId, goodsId, status, sellerId);
            out.write(new Gson().toJson(result));
        } catch (Exception e) {
            e.printStackTrace();
            out.write(new Gson().toJson(new Result(0, "操作失败", null)));
        }
    }

    @Override
    public void destroy() {
        favoriteService.shutdown(); // 关闭资源
    }
}

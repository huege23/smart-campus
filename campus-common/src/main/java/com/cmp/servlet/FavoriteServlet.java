package com.cmp.servlet;
import com.cmp.util.DBHelper;
import com.cmp.util.FavoriteService;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import redis.clients.jedis.Jedis;

@WebServlet("/user/goodslist/favorite")
public class FavoriteServlet extends BaseServlet {

    private FavoriteService favoriteService;
    public void init() {
        // 初始化数据库和Redis连接（保持原有逻辑）
        DBHelper db = new DBHelper();
        Jedis jedis = new Jedis("localhost", 6379);
        favoriteService = new FavoriteService(db, jedis);
    }
    public Result favorite(HttpServletRequest req, HttpServletResponse resp) {
        try {
            // 获取请求参数（保持原有逻辑）
            int viewerId = SessionUtils.getCurrentUserId(req.getSession()); // 当前登录用户ID
            int goodsId = Integer.parseInt(req.getParameter("goods_id"));
            int status = Integer.parseInt(req.getParameter("status")); // 1-收藏，0-取消收藏
            int sellerId = Integer.parseInt(req.getParameter("user_id")); // 卖家ID（receiver_id）

            return favoriteService.toggleFavorite(viewerId, goodsId, status, sellerId);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "操作失败", null);
        }
    }

    @Override
    public void destroy() {
        favoriteService.shutdown(); // 关闭资源
    }
}

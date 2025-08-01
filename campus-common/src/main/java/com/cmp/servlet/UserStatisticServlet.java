package com.cmp.servlet;

import com.cmp.biz.GoodsBiz;
import com.cmp.biz.RepairBiz;
import com.cmp.biz.UserBiz;
import com.cmp.dao.RepairDao;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/user/statistics/*")
public class UserStatisticServlet extends BaseServlet {
    UserBiz userBiz = new UserBiz();
    RepairBiz repairBiz = new RepairBiz();
    GoodsBiz goodsBiz = new GoodsBiz();

    // 处理获取注册天数的请求
    public Result registeredDays(HttpServletRequest req, HttpServletResponse resp) {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        try {
            int daysCount = userBiz.getRegisteredDays(userId);
            return new Result(1, "获取注册天数成功", daysCount);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "获取注册天数失败", null);
        }
    }

    // 处理获取发布的闲置物品数量的请求
    public Result usedGoodsCount(HttpServletRequest req, HttpServletResponse resp) {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        try {
            int goodsCount = goodsBiz.getUsedGoodsCount(userId);
            return new Result(1, "获取发布的闲置物品数量成功", goodsCount);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "获取发布的闲置物品数量失败", null);
        }
    }

    // 处理获取今日报修订单数量的请求
    public Result repairOrdersCount(HttpServletRequest req, HttpServletResponse resp) {
        int userId = SessionUtils.getCurrentUserId(req.getSession());  // 获取当前用户 ID
        try {
            int repairCount = repairBiz.getRepairOrdersCount(userId);
            return new Result(1, "获取报修订单数量成功", repairCount);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "获取报修订单数量失败", null);
        }
    }
}

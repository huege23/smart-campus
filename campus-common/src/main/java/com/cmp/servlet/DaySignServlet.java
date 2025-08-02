package com.cmp.servlet;

import com.cmp.servlet.BaseServlet;
import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;
import com.cmp.util.SignService;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/user/goods/*")
public class DaySignServlet extends BaseServlet {
    private SignService signService;

    @Override
    public void init() {
        try {
            DBHelper db = new DBHelper();
            // 初始化Jedis连接池
            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(10);
            JedisPool jedisPool = new JedisPool(config, "localhost", 6379);
            signService = new SignService(db, jedisPool);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("初始化签到服务失败", e);
        }
    }

    public Result sign(HttpServletRequest req, HttpServletResponse resp) {
        try {
            // 1. 获取当前登录用户ID
            int userId = SessionUtils.getCurrentUserId(req.getSession());
            if (userId <= 0) {
                return new Result(0, "请先登录", null);
            }
            // 2. 获取可选参数：签到日期（默认当天）
            String dateStr = req.getParameter("date");
            LocalDate date = null;
            if (dateStr != null && !dateStr.isEmpty()) {
                date = LocalDate.parse(dateStr);
            }
            // 3. 调用服务层执行签到
            boolean success = signService.sign(userId, date);
            // 4. 直接返回Result对象
            return success ?
                    new Result(1, "签到成功", null) :
                    new Result(0, "今日已签到", null);

        } catch (DateTimeParseException e) {
            return new Result(0, "日期格式错误（正确格式：yyyy-MM-dd）", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "签到失败：" + e.getMessage(), null); // 直接返回Result
        }
    }

    public Result checkSign(HttpServletRequest req, HttpServletResponse resp) {
        try {
            //获取当前登录用户ID
            int userId = SessionUtils.getCurrentUserId(req.getSession());
            if (userId <= 0) {
                return new Result(0, "请先登录", null);
            }
            LocalDate date = null;
            // 查询的日期（默认当天）
//            String dateStr = req.getParameter("date");
//            if (dateStr != null && !dateStr.isEmpty()) {
//                date = LocalDate.parse(dateStr);
                date = LocalDate.now(); // 默认检查当天
            //调用服务层检查是否已签到
            boolean isSigned = signService.checkUser(userId, date);
            //返回结果，包含是否已签到的状态
            return new Result(1, "查询成功",isSigned);
        } catch (DateTimeParseException e) {
            return new Result(0, "日期格式错误（正确格式：yyyy-MM-dd）", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "查询签到状态失败：" + e.getMessage(), null);
        }
    }

    public Result getSignedDays(HttpServletRequest req, HttpServletResponse resp) {
        try {
            int userId = SessionUtils.getCurrentUserId(req.getSession());
            if (userId <= 0) {
                return new Result(0, "请先登录", null);
            }
            // 获取前端传递的年份和月份（如 2025-07）
            String yearMonth = req.getParameter("yearMonth");
            List<Integer> signedDays = signService.getSignedDays(userId, yearMonth);
            return new Result(1, "查询成功", signedDays);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "查询失败", null);
        }
    }

    //获取统计数据
    public Result getSignStats(HttpServletRequest req, HttpServletResponse resp) {
        try {
            int userId = SessionUtils.getCurrentUserId(req.getSession());
            if (userId <= 0) {
                return new Result(0, "请先登录", null);
            }
            String yearMonth = req.getParameter("yearMonth");
            if (yearMonth == null || yearMonth.length() != 6) {
                return new Result(0, "月份格式错误（应为yyyyMM）", null);
            }

            String sql = "SELECT total_days, max_continuous_days FROM user_sign_redis " +
                    "WHERE user_id = ? AND `year_month` = ?";
            DBHelper db = new DBHelper();
            Map<String, Object> stats = db.querySingle(sql, userId, yearMonth);

            if (stats == null) {
                // 若当月无签到记录，返回默认值
                stats = new HashMap<>();
                stats.put("totalDays", 0);
                stats.put("maxContinuousDays", 0);
            }
            return new Result(1, "查询成功", stats);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "查询统计失败", null);
        }
    }


    @Override
    public void destroy() {
        if (signService != null) {
            signService.shutdown();
        }
    }
}

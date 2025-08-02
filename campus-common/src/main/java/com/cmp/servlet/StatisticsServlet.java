package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.biz.UserBiz;
import com.cmp.util.RedisService;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/admin/statistics/*")  // 映射到此路径
public class StatisticsServlet extends BaseServlet {

    private UserBiz userBiz = new UserBiz();  // 业务层实例
    private RepairBiz repairBiz = new RepairBiz();
    // 使用Redis缓存存储数据
    private RedisService redisService = new RedisService();

    /**
     * 获取用户统计信息
     * 当请求路径为 /admin/users/statistics 时，自动调用此方法
     */
//    public Object getUserStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        Map<String, Object> stats = userBiz.getUserStatistics();  // 获取用户统计数据
//        return new Result(1, stats);  // 返回封装好的成功结果
//    }
    public Object getUserStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 尝试从 Redis 获取用户统计数据
        Map<String, String> cachedStats = redisService.getUserStatistics();

        // 如果 Redis 中没有缓存，查询数据库并缓存到 Redis
        if (cachedStats == null) {
            Map<String, Object> stats = userBiz.getUserStatistics();  // 从数据库获取统计数据

            // 缓存到 Redis
            redisService.cacheUserStatistics(stats);

            // 返回查询到的统计数据
            return new Result(1, stats);
        } else {
            // 如果缓存中有数据，转换为所需格式并返回
            Map<String, Object> result = new HashMap<>();
            result.put("totalUsers", Integer.parseInt(cachedStats.get("totalUsers")));
            result.put("registeredUsers", Integer.parseInt(cachedStats.get("registeredUsers")));
            result.put("unactivatedUsers", Integer.parseInt(cachedStats.get("unactivatedUsers")));
            result.put("todayRegisteredUsers", Integer.parseInt(cachedStats.get("todayRegisteredUsers")));

            return new Result(1, result);  // 返回缓存的统计数据
        }
    }


    // 处理获取报修统计的请求
//    public Object getRepairStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        try {
//            Map<String, Object> statistics = repairBiz.getRepairStatistics();
//            return new Result(1, statistics);
//        } catch (Exception e) {
//            e.printStackTrace();
//            return new Result(0, "获取报修统计数据失败");  // 返回失败的结果
//        }
//    }

//    // 获取报修统计信息
//    public Object getRepairStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        // 尝试从 Redis 获取报修统计数据
//        Map<String, String> cachedStats = redisService.getRepairStatistics();
//
//        // 如果 Redis 中没有缓存，查询数据库并缓存到 Redis
//        if (cachedStats == null) {
//            Map<String, Object> stats = repairBiz.getRepairStatistics();  // 从数据库获取报修统计数据
//
//            // 缓存到 Redis
//            redisService.cacheRepairStatistics(stats);
//
//            // 返回查询到的报修统计数据
//            return new Result(1, stats);
//        } else {
//            // 如果缓存中有数据，转换为所需格式并返回
//            Map<String, Object> result = new HashMap<>();
//            result.put("todayRepairs", Integer.parseInt(cachedStats.get("todayRepairs")));
//            result.put("totalRepairs", Integer.parseInt(cachedStats.get("totalRepairs")));
//            result.put("repairStatusCounts", cachedStats);  // 可以将状态统计也从缓存中获取
//
//            return new Result(1, result);  // 返回缓存的统计数据
//        }
//    }

    // 获取报修统计信息（从 HTTP 请求中获取）
    public Object getRepairStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        // 尝试从 Redis 获取报修统计数据
        Map<String, String> cachedStats = redisService.getRepairStatistics();

        // 如果 Redis 中没有缓存，查询数据库并缓存到 Redis
        if (cachedStats == null) {
            Map<String, Object> stats = repairBiz.getRepairStatistics();  // 从数据库获取报修统计数据

            // 缓存到 Redis
            redisService.cacheRepairStatistics(stats);

            // 返回查询到的报修统计数据
            return new Result(1, stats);
        } else {
            // 如果缓存中有数据，转换为所需格式并返回
            Map<String, Object> result = new HashMap<>();

            // 确保 "todayRepairs" 和 "totalRepairs" 转换为整数
            result.put("todayRepairs", Integer.parseInt(cachedStats.get("todayRepairs")));
            result.put("totalRepairs", Integer.parseInt(cachedStats.get("totalRepairs")));

            // 处理 "repairStatusCounts"，将其从 String 转换为 Integer
            Map<String, Integer> repairStatusCounts = new HashMap<>();
            String repairStatusCountsStr = cachedStats.get("repairStatusCounts");
            if (repairStatusCountsStr != null) {
                // 解析 "repairStatusCounts" 字符串，假设它是一个格式类似于 "{待处理=8, 已派工=1, 处理中=0, 已完成=11}" 的字符串
                String[] statuses = repairStatusCountsStr.replace("{", "").replace("}", "").split(",");
                for (String status : statuses) {
                    String[] parts = status.split("=");
                    if (parts.length == 2) {
                        repairStatusCounts.put(parts[0].trim(), Integer.parseInt(parts[1].trim()));
                    }
                }
            }

            result.put("repairStatusCounts", repairStatusCounts);  // 返回处理过的状态统计

            return new Result(1, result);  // 返回缓存的统计数据
        }
    }
}

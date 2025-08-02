package com.cmp.util;


import com.cmp.dao.RepairDao;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.resps.Tuple;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RedisService {
    private Jedis jedis;

    public RedisService() {
        // 连接本地 Redis 实例
        this.jedis = new Jedis("localhost", 6379);
    }

    // 获取 Redis 连接
    public Jedis getJedis() {
        return jedis;
    }

    // 更新维修人员的维修数
    public void updateRepairStaffRanking(int staffId, int increment) {
        // ZINCRBY：增加维修人员的维修单数（分数）
        jedis.zincrby("repair_staff_ranking", increment, String.valueOf(staffId));
    }

    // 获取维修人员的实时排名
//    public List<Map<String, Object>> getTopRepairStaff(int limit) {
//
//        // 获取 Redis 中排名前 N 的维修人员
//        List<Tuple> topStaffTuples = jedis.zrevrangeWithScores("repair_staff_ranking", 0, limit - 1);
//
//        // 构建一个列表，用于存储最终的结果
//        List<Map<String, Object>> topStaffList = new ArrayList<>();
//
//        for (Tuple tuple : topStaffTuples) {
//            String staffId = tuple.getElement();  // 获取 staffId
//            double completedRepairs = tuple.getScore();  // 获取该维修人员的完成单数（分数）
//
//            RepairDao dao = new RepairDao();
//            // 查询该维修人员的姓名
//            String staffName = dao.getStaffName(Integer.parseInt(staffId));
//
//            // 将维修人员的 ID、姓名、完成单数封装到 Map 中
//            Map<String, Object> staffData = new HashMap<>();
//            staffData.put("staffId", staffId);
//            staffData.put("name", staffName);
//            staffData.put("completedRepairs", completedRepairs);
//
//            // 添加到结果列表
//            topStaffList.add(staffData);
//        }
//
//        return topStaffList;
//    }
    // 获取维修人员的实时排名
    public List<Map<String, Object>> getTopRepairStaff(int limit) {
        List<Map<String, Object>> topStaffList = new ArrayList<>();

        try (Jedis jedis = getJedis()) {
            // 获取 Redis 中排名前 N 的维修人员
            List<Tuple> topStaffTuples = jedis.zrevrangeWithScores("repair_staff_ranking", 0, limit - 1);

            for (Tuple tuple : topStaffTuples) {
                String staffId = tuple.getElement();
                double completedRepairs = tuple.getScore();

                // 先尝试从 Redis 获取维修人员姓名
                String staffName = getStaffNameFromCache(Integer.parseInt(staffId));

                // 如果缓存中没有找到姓名，查询数据库并缓存到 Redis
                if (staffName == null) {
                    RepairDao dao = new RepairDao();
                    staffName = dao.getStaffName(Integer.parseInt(staffId));  // 从数据库获取姓名
                    cacheStaffName(Integer.parseInt(staffId), staffName);  // 缓存到 Redis
                }

                Map<String, Object> staffData = new HashMap<>();
                staffData.put("staffId", staffId);
                staffData.put("name", staffName);
                staffData.put("completedRepairs", completedRepairs);

                topStaffList.add(staffData);
            }
        }
        return topStaffList;
    }




    // 存储维修人员姓名到 Redis
    public void cacheStaffName(int staffId, String staffName) {
        try (Jedis jedis = getJedis()) {
            String key = "staff_names";  // 用于存储所有维修人员姓名的 Redis 键
            jedis.hset(key, String.valueOf(staffId), staffName);  // 使用 Hash 类型存储 staffId 和 staffName
            jedis.expire(key, 1800);  // 设置缓存过期时间为 30分钟
        }
    }

    // 从 Redis 获取维修人员姓名
    public String getStaffNameFromCache(int staffId) {
        try (Jedis jedis = getJedis()) {
            String key = "staff_names";
            return jedis.hget(key, String.valueOf(staffId));  // 获取指定 staffId 对应的姓名
        }
    }



    // 离职时删除该维修人员排名
    public void removeRepairStaffRanking(int staffId) {
        jedis.zrem("repair_staff_ranking", String.valueOf(staffId));
    }

    // 清除历史排名数据
    public void clearRankingDataInRedis() {
        jedis.del("repair_staff_ranking"); // 删除历史数据
    }

    // 存储用户统计数据到 Redis
    public void cacheUserStatistics(Map<String, Object> stats) {
        String key = "user_statistics";  // Redis 中的缓存键
//        jedis.hset(key, (Map) stats);  // 使用 hash 类型存储
        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            jedis.hset(key, entry.getKey(), String.valueOf(entry.getValue()));
        }
        jedis.expire(key, 120);  // 设置缓存过期时间为 2 分钟
    }

    // 从 Redis 获取用户统计数据
    public Map<String, String> getUserStatistics() {
        String key = "user_statistics";
        if (jedis.exists(key)) {
            // 如果缓存存在，直接返回缓存数据
            return jedis.hgetAll(key);
        }
        return null;  // 返回 null 表示没有缓存
    }

    // 存储报修统计数据到 Redis
    public void cacheRepairStatistics(Map<String, Object> stats) {
        String key = "repair_statistics";  // Redis 中的缓存键
//        jedis.hset(key, (Map) stats);  // 使用 hash 类型存储
        for (Map.Entry<String, Object> entry : stats.entrySet()) {
            jedis.hset(key, entry.getKey(), String.valueOf(entry.getValue()));  // 将每个字段和值逐个写入
        }

        jedis.expire(key, 120);  // 设置缓存过期时间为 2 分钟
    }

    // 从 Redis 获取报修统计数据
    public Map<String, String> getRepairStatistics() {
        String key = "repair_statistics";
        if (jedis.exists(key)) {
            // 如果缓存存在，直接返回缓存数据
            return jedis.hgetAll(key);
        }
        return null;  // 返回 null 表示没有缓存
    }



    // 关闭 Redis 连接
    public void close() {
        if (jedis != null) {
            jedis.close();
        }
    }
}


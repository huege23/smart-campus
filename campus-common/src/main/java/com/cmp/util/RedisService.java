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
    public List<Map<String, Object>> getTopRepairStaff(int limit) {

        // 获取 Redis 中排名前 N 的维修人员
        List<Tuple> topStaffTuples = jedis.zrevrangeWithScores("repair_staff_ranking", 0, limit - 1);

        // 构建一个列表，用于存储最终的结果
        List<Map<String, Object>> topStaffList = new ArrayList<>();

        for (Tuple tuple : topStaffTuples) {
            String staffId = tuple.getElement();  // 获取 staffId
            double completedRepairs = tuple.getScore();  // 获取该维修人员的完成单数（分数）

            RepairDao dao = new RepairDao();
            // 查询该维修人员的姓名
            String staffName = dao.getStaffName(Integer.parseInt(staffId));

            // 将维修人员的 ID、姓名、完成单数封装到 Map 中
            Map<String, Object> staffData = new HashMap<>();
            staffData.put("staffId", staffId);
            staffData.put("name", staffName);
            staffData.put("completedRepairs", completedRepairs);

            // 添加到结果列表
            topStaffList.add(staffData);
        }

        return topStaffList;
    }

    // 离职时删除该维修人员排名
    public void removeRepairStaffRanking(int staffId) {
        jedis.zrem("repair_staff_ranking", String.valueOf(staffId));
    }

    // 清除历史排名数据
    public void clearRankingDataInRedis() {
        jedis.del("repair_staff_ranking"); // 删除历史数据
    }

    // 关闭 Redis 连接
    public void close() {
        if (jedis != null) {
            jedis.close();
        }
    }
}


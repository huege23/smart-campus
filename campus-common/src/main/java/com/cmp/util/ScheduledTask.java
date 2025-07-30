package com.cmp.util;

import com.cmp.biz.RepairBiz;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ScheduledTask {
    private final RepairBiz repairBiz = new RepairBiz();
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();


    public void start() {
        // 每周一执行一次任务
        scheduler.scheduleAtFixedRate(() -> {
            // 清空 Redis 中的历史排名数据
            repairBiz.clearRankingDataInRedis();

            // 重新从数据库中获取每个维修人员的完成单数
            repairBiz.migrateDataToRedis();

        }, 0, 7, TimeUnit.DAYS);  // 每7天执行一次，即每周执行
    }

    public void shutdown() {
        scheduler.shutdown();  // 关闭线程池
    }
}

package com.cmp.servlet;

import com.cmp.util.DBHelper;
import com.cmp.vo.Result;
import redis.clients.jedis.Jedis;
import java.util.*;
import java.util.concurrent.*;

public class FavoriteService {
    // Redis键前缀
    private static final String REDIS_KEY_FAVORITE_STATUS = "favorite:status:"; // 存储用户收藏状态
    private static final String REDIS_KEY_FAVORITE_COUNT = "favorite:count:";   // 存储收藏总数（对应goods.view_count）
    private static final String REDIS_KEY_SYNC_SET = "favorite:sync";           // 待同步商品ID集合
    private static final long SYNC_INTERVAL = 30 * 1000; // 30秒同步一次数据库

    // 初始化资源
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private final DBHelper db;
    private final Jedis jedis;

    public FavoriteService(DBHelper db, Jedis jedis) {
        this.db = db;
        this.jedis = jedis;
        // 启动定时同步任务
        scheduler.scheduleAtFixedRate(this::syncToDatabase, SYNC_INTERVAL, SYNC_INTERVAL, TimeUnit.MILLISECONDS);
    }

    /**
     * 用户切换收藏状态（核心接口）
     * @param viewerId  当前操作用户ID（commenter_id）
     * @param goodsId   商品ID
     * @param newStatus 新状态（1-收藏，0-取消收藏）
     * @param sellerId  卖家ID（receiver_id）
     */
    public Result toggleFavorite(int viewerId, int goodsId, int newStatus, int sellerId) {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            // 1. 生成Redis键
            String statusKey = REDIS_KEY_FAVORITE_STATUS + goodsId; // 例如：favorite:status:1001
            String countKey = REDIS_KEY_FAVORITE_COUNT + goodsId;   // 例如：favorite:count:1001

            // 2. 更新用户收藏状态（Hash结构：field=用户ID，value=收藏状态）
            jedis.hset(statusKey, String.valueOf(viewerId), String.valueOf(newStatus));

            // 3. 更新收藏总数（String结构：原子增减）
            if (newStatus == 1) {
                jedis.incr(countKey); // 收藏：总数+1
            } else {
                jedis.decr(countKey); // 取消收藏：总数-1（Redis会自动处理负数，同步时会修正）
            }

            // 4. 标记商品需要同步到数据库
            jedis.sadd(REDIS_KEY_SYNC_SET, String.valueOf(goodsId));

            // 5. 设置缓存过期时间（1小时，避免内存溢出）
            jedis.expire(statusKey, 3600);
            jedis.expire(countKey, 3600);

            return new Result(1, "操作成功", null);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "操作失败", null);
        }
    }

    /**
     * 获取商品收藏信息（用于前端展示）
     * @param viewerId 当前用户ID
     * @param goodsId  商品ID
     * @return 包含：isFavorite（用户是否收藏）、favoriteCount（总收藏数）
     */
    public Map<String, Object> getFavoriteInfo(int viewerId, int goodsId) {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            Map<String, Object> result = new HashMap<>();
            String statusKey = REDIS_KEY_FAVORITE_STATUS + goodsId;
            String countKey = REDIS_KEY_FAVORITE_COUNT + goodsId;

            // 1. 获取总收藏数（优先查Redis，未命中则查数据库）
            String countStr = jedis.get(countKey);
            int favoriteCount;
            if (countStr != null) {
                favoriteCount = Integer.parseInt(countStr);
            } else {
                // 从数据库goods表的view_count字段获取
                favoriteCount = getFavoriteCountFromDB(goodsId);
                // 回写Redis缓存
                jedis.setex(countKey, 3600, String.valueOf(favoriteCount));
            }

            // 2. 获取用户收藏状态（优先查Redis，未命中则查数据库）
            String isFavoriteStr = jedis.hget(statusKey, String.valueOf(viewerId));
            int isFavorite;
            if (isFavoriteStr != null) {
                isFavorite = Integer.parseInt(isFavoriteStr);
            } else {
                // 从数据库comment_favorite表的is_favorite字段获取
                isFavorite = getFavoriteStatusFromDB(viewerId, goodsId);
                // 回写Redis缓存
                jedis.hset(statusKey, String.valueOf(viewerId), String.valueOf(isFavorite));
                jedis.expire(statusKey, 3600);
            }

            result.put("isFavorite", isFavorite);
            result.put("favoriteCount", favoriteCount);
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            // 异常时直接查数据库
            return getFavoriteInfoFromDB(viewerId, goodsId);
        }
    }

    /**
     * 定时同步Redis数据到数据库
     */
    private void syncToDatabase() {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            // 获取所有需要同步的商品ID
            Set<String> goodsIdSet = jedis.smembers(REDIS_KEY_SYNC_SET);
            if (goodsIdSet.isEmpty()) {
                return; // 无数据需要同步
            }

            // 逐个同步商品
            for (String goodsIdStr : goodsIdSet) {
                int goodsId = Integer.parseInt(goodsIdStr);
                syncSingleGoods(goodsId);
                // 同步完成后从集合中移除
                jedis.srem(REDIS_KEY_SYNC_SET, goodsIdStr);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 同步单个商品的收藏数据到数据库
     */
    private void syncSingleGoods(int goodsId) {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            String statusKey = REDIS_KEY_FAVORITE_STATUS + goodsId;
            String countKey = REDIS_KEY_FAVORITE_COUNT + goodsId;

            // 1. 同步收藏总数到goods.view_count
            String countStr = jedis.get(countKey);
            if (countStr != null) {
                int newCount = Integer.parseInt(countStr);
                // 修正负数（避免取消收藏导致的异常）
                newCount = Math.max(newCount, 0);
                // 更新goods表的view_count字段
                String updateCountSql = "UPDATE goods SET view_count = ? WHERE id = ?";
                db.update(updateCountSql, newCount, goodsId);
            }

            // 2. 同步用户收藏状态到comment_favorite.is_favorite
            Map<String, String> userStatusMap = jedis.hgetAll(statusKey);
            for (Map.Entry<String, String> entry : userStatusMap.entrySet()) {
                int userId = Integer.parseInt(entry.getKey()); // commenter_id
                int isFavorite = Integer.parseInt(entry.getValue());

                // 检查该用户是否已有记录
                String checkSql = "SELECT id FROM comment_favorite WHERE goods_id = ? AND commenter_id = ?";
                List<Map<String, Object>> existResult = db.query(checkSql, goodsId, userId);

                if (existResult.isEmpty()) {
                    // 无记录：仅当收藏状态为1时插入（避免冗余0状态记录）
                    if (isFavorite == 1) {
                        // 获取卖家ID作为receiver_id（从goods表查询）
                        int sellerId = getSellerIdFromDB(goodsId);
                        String insertSql = "INSERT INTO comment_favorite " +
                                "(goods_id, commenter_id, receiver_id, is_favorite) " +
                                "VALUES (?, ?, ?, ?)";
                        db.update(insertSql, goodsId, userId, sellerId, isFavorite);
                    }
                } else {
                    // 有记录：更新is_favorite状态
                    String updateSql = "UPDATE comment_favorite SET is_favorite = ? " +
                            "WHERE goods_id = ? AND commenter_id = ?";
                    db.update(updateSql, isFavorite, goodsId, userId);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ------------------------- 数据库辅助方法 -------------------------
    /**
     * 从goods表获取收藏总数（view_count）
     */
    private int getFavoriteCountFromDB(int goodsId) {
        String sql = "SELECT view_count FROM goods WHERE id = ?";
        List<Map<String, Object>> result = db.query(sql, goodsId);
        return result.isEmpty() ? 0 : (int) result.get(0).get("view_count");
    }

    /**
     * 从comment_favorite表获取用户收藏状态
     */
    private int getFavoriteStatusFromDB(int viewerId, int goodsId) {
        String sql = "SELECT is_favorite FROM comment_favorite " +
                "WHERE goods_id = ? AND commenter_id = ? LIMIT 1";
        List<Map<String, Object>> result = db.query(sql, goodsId, viewerId);
        return result.isEmpty() ? 0 : (int) result.get(0).get("is_favorite");
    }

    /**
     * 从goods表获取卖家ID（用于插入comment_favorite的receiver_id）
     */
    private int getSellerIdFromDB(int goodsId) {
        String sql = "SELECT seller_id FROM goods WHERE id = ?";
        List<Map<String, Object>> result = db.query(sql, goodsId);
        return result.isEmpty() ? 0 : (int) result.get(0).get("seller_id");
    }

    /**
     * 从数据库获取完整收藏信息（Redis异常时降级使用）
     */
    private Map<String, Object> getFavoriteInfoFromDB(int viewerId, int goodsId) {
        Map<String, Object> result = new HashMap<>();
        result.put("favoriteCount", getFavoriteCountFromDB(goodsId));
        result.put("isFavorite", getFavoriteStatusFromDB(viewerId, goodsId));
        return result;
    }

    /**
     * 关闭资源
     */
    public void shutdown() {
        scheduler.shutdown();
        jedis.close();
    }
}

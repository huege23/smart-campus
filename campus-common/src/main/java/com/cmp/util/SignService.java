package com.cmp.util;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SignService {
    private final DBHelper db;
    private final JedisPool jedisPool;
    private static final String REDIS_KEY_PREFIX = "user:sign:%d:%s";

    public SignService(DBHelper db, JedisPool jedisPool) {
        this.db = db;
        this.jedisPool = jedisPool;
    }

    public boolean sign(int userId, LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        String yearMonth = date.format(DateTimeFormatter.ofPattern("yyyyMM"));
        String redisKey = String.format(REDIS_KEY_PREFIX, userId, yearMonth);
        int dayOfMonth = date.getDayOfMonth();
        int bitOffset = dayOfMonth - 1;

        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            boolean isSigned = jedis.getbit(redisKey, bitOffset);
            if (isSigned) {
                return false;
            }
            jedis.setbit(redisKey, bitOffset, true);
            // 异步同步到数据库
            new Thread(() -> syncToDB(userId, redisKey, yearMonth)).start();
            return true;
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    /**
     * 检查用户在指定日期是否已签到
     * @param userId 用户ID
     * @param date 要检查的日期
     * @return 是否已签到
     */
    public boolean checkUser(int userId, LocalDate date) {
        String yearMonth = date.format(DateTimeFormatter.ofPattern("yyyyMM"));
        String redisKey = String.format("user:sign:%d:%s", userId, yearMonth);

        // 计算日期对应的bit偏移量
        int dayOfMonth = date.getDayOfMonth();
        int bitOffset = dayOfMonth - 1;

        // 从Redis中检查该bit位是否为1
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.getbit(redisKey, bitOffset);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Integer> getSignedDays(int userId, String yearMonth) {
        String redisKey = String.format("user:sign:%d:%s", userId, yearMonth);
        Jedis jedis = null;
        byte[] bitmapBytes = null;
        try {
            jedis = jedisPool.getResource();
            bitmapBytes = jedis.get(redisKey.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("获取 Redis Bitmap 失败：" + e.getMessage());
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }

        List<Integer> signedDays = new ArrayList<>();
        if (bitmapBytes == null || bitmapBytes.length == 0) {
            return signedDays;
        }

        for (int byteIndex = 0; byteIndex < bitmapBytes.length; byteIndex++) {
            byte b = bitmapBytes[byteIndex];
            for (int bitIndex = 7; bitIndex >= 0; bitIndex--) {
                // 计算实际日期：byteIndex*8 + (7-bitIndex) + 1
                int day = byteIndex * 8 + (7 - bitIndex) + 1;
                if ((b & (1 << bitIndex)) != 0) {
                    signedDays.add(day);
                }
            }
        }
        return signedDays;
    }

    private void syncToDB(int userId, String redisKey, String yearMonth) {
        Jedis jedis = null;
        try {
            jedis = jedisPool.getResource();
            byte[] bitmapBytes = jedis.get(redisKey.getBytes());
            if (bitmapBytes == null) {
                return;
            }

            long signBitmap = 0;
            // 处理Redis返回的每个字节
            for (int byteIndex = 0; byteIndex < bitmapBytes.length; byteIndex++) {
                byte b = bitmapBytes[byteIndex];
                // 处理字节中的每个位(从最高位到最低位，符合Redis存储顺序)
                for (int bitIndex = 7; bitIndex >= 0; bitIndex--) {
                    int globalBitOffset = byteIndex * 8 + (7 - bitIndex); // 计算对应的天数(0-30)
                    if (globalBitOffset > 30) break; // 月份最多31天(位0-30)

                    if ((b & (1 << bitIndex)) != 0) {
                        signBitmap |= 1L << globalBitOffset;
                    }
                }
            }

            System.out.println("用户" + userId + "在" + yearMonth + "的signBitmap：" + signBitmap);
            System.out.println("二进制：" + Long.toBinaryString(signBitmap));

            // 计算统计信息
            int totalDays = Long.bitCount(signBitmap);
            int maxContinuousDays = 0;
            int currentContinuous = 0;

            // 计算最大连续签到天数
            for (int i = 0; i < 31; i++) {
                if ((signBitmap & (1L << i)) != 0) {
                    currentContinuous++;
                    maxContinuousDays = Math.max(maxContinuousDays, currentContinuous);
                } else {
                    currentContinuous = 0;
                }
            }

            // 执行数据库操作
            String sql = "INSERT INTO user_sign_redis (" +
                    "user_id, sign_key, sign_bitmap, `year_month`, total_days, max_continuous_days" +
                    ") VALUES (?, ?, ?, ?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE " +
                    "sign_bitmap = VALUES(sign_bitmap), " +
                    "total_days = VALUES(total_days), " +
                    "max_continuous_days = VALUES(max_continuous_days), " +
                    "update_time = CURRENT_TIMESTAMP";

            db.update(sql, userId, redisKey, signBitmap, yearMonth, totalDays, maxContinuousDays);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (jedis != null) {
                jedis.close();
            }
        }
    }

    public void shutdown() {
        jedisPool.close();
    }
}

package com.cmp.dao.impl;

import com.cmp.dao.MessageDao;
import com.cmp.entity.Message;
import com.cmp.util.DBHelper;
import com.cmp.util.Utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MessageDaoImpl implements MessageDao {

    private final DBHelper db = new DBHelper();

    /**
     * 管理员端的消息操作
     * @param msg
     * @return
     */

    @Override
    public int save(Message msg) {
        System.out.println("Inserting message: " + msg);
        String sql = "INSERT INTO message (title, content, type, sender_id, receiver_id) VALUES (?, ?, ?, ?, ?)";
        return db.update(sql, msg.getTitle(), msg.getContent(), msg.getType(), msg.getSenderId(), msg.getReceiverId());
    }

    // 查询所有已注册用户的ID
    @Override
    public List<Integer> findAllRegisteredUserIds() {
        String sql = "SELECT id FROM user WHERE registered = true AND role = 0";  // 查询已注册用户的ID
        List<Map<String, Object>> result = db.query(sql);
        List<Integer> userIds = new ArrayList<>();
        for (Map<String, Object> row : result) {
            userIds.add((Integer) row.get("id"));
        }
        return userIds;
    }

    @Override
    public void saveByGroup(List<Message> messages) {
        String sql = "INSERT INTO message (title, content, type, sender_id, receiver_id) VALUES (?, ?, ?, ?, ?)";
        List<Object[]> paramsList = new ArrayList<>();
        for (Message message : messages) {
            Object[] params = {message.getTitle(), message.getContent(), message.getType(), message.getSenderId(), message.getReceiverId()};
            paramsList.add(params);
        }
        db.batchUpdate(sql, paramsList);  // 批量插入
    }

    @Override
    public Object findByPage(String title, Integer type, String startDate, String endDate, int page, int size) {

        List<Object> params = new ArrayList<>();
        String where = " where 1=1";
        where += Utils.appendSqlParameter(title, " and title like concat('%', ?, '%')", params);
        // 如果 type 不是 ALL，则添加 type 查询条件
        if (type != null && type != -1) {  // -1 表示所有类型
            where += " and type = ?";
            params.add(type);
        }
        where += Utils.appendSqlParameter(startDate , " and updated_at >= ?", params);
        where += Utils.appendSqlParameter(endDate , " and updated_at <= ?", params);

        String countSql = "select count(*) from message " + where;
        int total = db.count(countSql, params.toArray());

        // 查询分页数据
        String dataSql = "SELECT id, title, type, sender_id, " +
                "DATE_FORMAT(updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at FROM message" + where +
                " ORDER BY updated_at DESC LIMIT ?, ?";


        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add((page - 1) * size);
        pageParams.add(size);

        List<Map<String, Object>> list = db.query(dataSql, pageParams.toArray());

        // 转换 type 字段为 0 或 1
        for (Map<String, Object> row : list) {
            Object typeValue = row.get("type");
            if (typeValue instanceof Boolean) {
                row.put("type", (Boolean) typeValue ? 1 : 0);  // 将布尔值转换为 1 或 0
            }
        }

        // 返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("total", total); // 总记录数
        result.put("list", list);   // 分页数据
        return result;
    }


    @Override
    public int revokeById(int id) {
        String sql = "DELETE FROM message WHERE id = ?";
        return db.update(sql, id);
    }

    @Override
    public int deleteBatch(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) return 0;
        StringBuilder sql = new StringBuilder("DELETE FROM message WHERE id IN (");
        sql.append("?,".repeat(ids.size()));
        sql.setLength(sql.length() - 1); // 去掉最后的 ,
        sql.append(")");
        return db.update(sql.toString(), ids.toArray());
    }


    /**
     * 用户端的消息操作
     * @param userId
     * @return
     */


    // 获取未读消息数
    public int getUnreadCount(int userId) {
        String sql = "SELECT count(*) FROM message WHERE receiver_id = ? AND read_flag = false";
        return db.count(sql, userId);
    }

    // 查询用户消息（分页）
    public Object findMessagesByUser(int userId, Integer type, int page, int size) {
        List<Object> params = new ArrayList<>();
        String where = " WHERE receiver_id = ?";
        params.add(userId);  // 只查询该用户的消息

        // 先只做简单的查询
//        where += Utils.appendSqlParameter(title, " AND title LIKE concat('%', ?, '%')", params);
        if (type != null && type != -1) {  // -1 表示所有类型
            where += " and type = ?";
            params.add(type);
        }
//        where += Utils.appendSqlParameter(startDate, " AND updated_at >= ?", params);
//        where += Utils.appendSqlParameter(endDate, " AND updated_at <= ?", params);

        String countSql = "SELECT count(*) FROM message" + where;
        int total = db.count(countSql, params.toArray());

        String dataSql = "SELECT id, title, content, type, read_flag, " +
                "DATE_FORMAT(updated_at, '%Y-%m-%d %H:%i:%s') AS updated_at FROM message" + where +
                " ORDER BY updated_at DESC LIMIT ?, ?";
        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add((page - 1) * size);
        pageParams.add(size);

        List<Map<String, Object>> list = db.query(dataSql, pageParams.toArray());

        for (Map<String, Object> row : list) {
            Object typeValue = row.get("type");
            if (typeValue instanceof Boolean) {
                row.put("type", (Boolean) typeValue ? 1 : 0);  // 将布尔值转换为 1 或 0
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("total", total);
        result.put("list", list);
        return result;
    }

    // 标记消息为已读
    public boolean updateMessageReadFlag(int messageId, int userId) {
        String sql = "UPDATE message SET read_flag = true WHERE id = ? AND receiver_id = ?";
        return db.update(sql, messageId, userId) > 0;  // 返回更新成功的行数
    }

    // 批量标记消息为已读
    public boolean batchUpdateReadFlag(List<Integer> messageIds, int userId) {
        if (messageIds == null || messageIds.isEmpty()) return false;

        StringBuilder sql = new StringBuilder("UPDATE message SET read_flag = true WHERE receiver_id = ? AND id IN (");
        sql.append("?,".repeat(messageIds.size()));
        sql.setLength(sql.length() - 1); // 去掉最后的 ,
        sql.append(")");

        // 构建参数数组: userId + 所有messageId
        List<Object> params = new ArrayList<>();
        params.add(userId);
        params.addAll(messageIds);

        return db.update(sql.toString(), params.toArray()) > 0;
    }



}

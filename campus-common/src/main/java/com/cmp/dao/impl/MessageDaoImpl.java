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

    @Override
    public int save(Message msg) {
        System.out.println("Inserting message: " + msg);
        String sql = "INSERT INTO message (title, content, type, sender_id, receiver_id) VALUES (?, ?, ?, ?, ?)";
        return db.update(sql, msg.getTitle(), msg.getContent(), msg.getType(), msg.getSenderId(), msg.getReceiverId());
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
        System.out.println(total);


        // 查询分页数据
        String dataSql = "SELECT title, type, sender_id AS senderId, " +
                "DATE_FORMAT(updated_at, '%Y-%m-%d %H:%i:%s') AS updatedAt FROM message" + where +
                " ORDER BY updatedAt DESC LIMIT ?, ?";

        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add((page - 1) * size);
        pageParams.add(size);

        List<Map<String, Object>> list = db.query(dataSql, pageParams.toArray());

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
}

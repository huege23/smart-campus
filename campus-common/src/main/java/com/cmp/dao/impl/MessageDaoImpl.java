package com.cmp.dao.impl;

import com.cmp.dao.MessageDao;
import com.cmp.entity.Message;
import com.cmp.util.DBHelper;

import java.util.ArrayList;
import java.util.List;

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
    public List<Message> findByPage(String title, Integer type, String startDate, String endDate, int page, int size) {
        StringBuilder sql = new StringBuilder("SELECT * FROM message WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + title + "%");
        }
        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND updated_at >= ?");
            params.add(startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND updated_at <= ?");
            params.add(endDate);
        }

        sql.append(" ORDER BY updated_at DESC");
        return db.query(sql.toString(), Message.class, params.toArray());
    }

    @Override
    public int count(String title, Integer type, String startDate, String endDate) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM message WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (title != null && !title.trim().isEmpty()) {
            sql.append(" AND title LIKE ?");
            params.add("%" + title + "%");
        }
        if (type != null) {
            sql.append(" AND type = ?");
            params.add(type);
        }
        if (startDate != null && !startDate.isEmpty()) {
            sql.append(" AND updated_at >= ?");
            params.add(startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            sql.append(" AND updated_at <= ?");
            params.add(endDate);
        }

        return db.count(sql.toString(), params.toArray());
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

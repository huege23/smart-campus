package com.cmp.dao;

import com.cmp.entity.RepairType;
import com.cmp.util.DBHelper;

import java.util.List;

public class RepairTypeDao {
    private final DBHelper db = new DBHelper();

    public List<RepairType> findAll(String name, int offset, int size) {
        String sql = "SELECT * FROM repair_type WHERE name LIKE ? ORDER BY created_at DESC LIMIT ?, ?";
        return db.query(sql, RepairType.class, "%" + name + "%", offset, size);
    }

    public long count(String name) {
        String sql = "SELECT COUNT(*) FROM repair_type WHERE name LIKE ?";
        return db.count(sql, "%" + name + "%");
    }

    public int insert(RepairType type) {
        String sql = "INSERT INTO repair_type(name, description) VALUES(?, ?)";
        return db.update(sql, type.getName(), type.getDescription());
    }

    public int update(RepairType type) {
        String sql = "UPDATE repair_type SET name = ?, description = ? WHERE id = ?";
        return db.update(sql, type.getName(), type.getDescription(), type.getId());
    }

    public boolean hasReference(int typeId) {
        String sql = "SELECT COUNT(*) FROM repair_request WHERE type_id = ?";
        return db.count(sql, typeId) > 0;
    }

    public int delete(int id) {
        String sql = "DELETE FROM repair_type WHERE id = ?";
        return db.update(sql, id);
    }
}


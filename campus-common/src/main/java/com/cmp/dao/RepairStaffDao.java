package com.cmp.dao;

import com.cmp.entity.RepairStaff;
import com.cmp.util.DBHelper;

import java.util.ArrayList;
import java.util.List;


public class RepairStaffDao {
    private final DBHelper db = new DBHelper();

    public List<RepairStaff> findAll(String name, String status, int offset, int size) {
        String sql = "SELECT * FROM repair_staff WHERE name LIKE ?";
        List<Object> params = new ArrayList<>();
        params.add("%" + name + "%");

        if (status != null && !status.isEmpty()) {
            sql += " AND status = ?";
            params.add(status);
        }

        sql += " ORDER BY created_at DESC LIMIT ?, ?";
        params.add(offset);
        params.add(size);

        return db.query(sql, RepairStaff.class, params.toArray());
    }

    public long count(String name, String status) {
        String sql = "SELECT COUNT(*) FROM repair_staff WHERE name LIKE ?";
        List<Object> params = new ArrayList<>();
        params.add("%" + name + "%");

        if (status != null && !status.isEmpty()) {
            sql += " AND status = ?";
            params.add(status);
        }

        return db.count(sql, params.toArray());
    }

    public int insert(RepairStaff staff) {
        String sql = "INSERT INTO repair_staff(name, contact, status) VALUES(?, ?, ?)";
        return db.update(sql, staff.getName(), staff.getContact(), staff.getStatus());
    }

    public int update(RepairStaff staff) {
        String sql = "UPDATE repair_staff SET name = ?, contact = ?, status = ? WHERE id = ?";
        return db.update(sql, staff.getName(), staff.getContact(), staff.getStatus(), staff.getId());
    }

    public int delete(int id) {
        String sql = "DELETE FROM repair_staff WHERE id = ?";
        return db.update(sql, id);
    }
}

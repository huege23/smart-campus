package com.cmp.biz;

import com.cmp.dao.RepairStaffDao;
import com.cmp.entity.RepairStaff;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairStaffBiz {
    private final RepairStaffDao dao = new RepairStaffDao();

    public Map<String, Object> queryByPage(String name, String status, int page, int size) {
        int offset = (page - 1) * size;
        List<RepairStaff> list = dao.findAll(name, status, offset, size);
        long total = dao.count(name, status);
        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", total);
        return result;
    }

    public boolean add(String name, String contact) {
        RepairStaff staff = new RepairStaff();
        staff.setName(name);
        staff.setContact(contact);
        staff.setStatus("1"); // 默认在职
        return dao.insert(staff) > 0;
    }

    public boolean update(int id, String name, String contact, String status) {
        RepairStaff staff = new RepairStaff(id, name, contact, status);
        return dao.update(staff) > 0;
    }

    public boolean delete(int id) {
        return dao.delete(id) > 0;
    }
}
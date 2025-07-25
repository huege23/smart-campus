package com.cmp.biz;

import com.cmp.dao.RepairTypeDao;
import com.cmp.entity.RepairType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairTypeBiz {
    private final RepairTypeDao dao = new RepairTypeDao();

    public Map<String, Object> queryByPage(String name, int page, int size) {
        int offset = (page - 1) * size;
        List<RepairType> list = dao.findAll(name, offset, size);
        long total = dao.count(name);
        Map<String, Object> map = new HashMap<>();
        map.put("list", list);
        map.put("total", total);
        return map;
    }

    public boolean add(String name, String description) {
        RepairType type = new RepairType();
        type.setName(name);
        type.setDescription(description);
        return dao.insert(type) > 0;
    }

    public boolean update(int id, String name, String description) {
        RepairType type = new RepairType();
        type.setId(id);
        type.setName(name);
        type.setDescription(description);
        return dao.update(type) > 0;
    }

    public boolean delete(int id) {
        if (dao.hasReference(id)) {
            return false;
        }
        return dao.delete(id) > 0;
    }
}
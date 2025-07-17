package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import jakarta.servlet.http.HttpServletRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentBiz {
    public Object query(HttpServletRequest req) {
        DBHelper db = new DBHelper();
        String studentId = req.getParameter("studentId");
        String name = req.getParameter("name");
        String className = req.getParameter("className");
        int page = Integer.parseInt(req.getParameter("page"));
        int size = Integer.parseInt(req.getParameter("rows"));

        List<Object> params = new ArrayList<>();
        String sql = "select * from user where role = 0"; // 学生

        // 如果有传递条件，才拼接
        sql += Utils.appendSqlParameter(studentId, " and user_code like concat('%', ?, '%')", params);
        sql += Utils.appendSqlParameter(name, " and name like concat('%', ?, '%')", params);
        sql += Utils.appendSqlParameter(className, " and class_name like concat('%', ?, '%')", params);


        int total = db.count(sql, params.toArray());
        sql += " limit ?,?";
        params.add((page - 1) * size);
        params.add(size);

        List<?> list = db.query(sql, params.toArray());
        return list;
//        return Map.of("total", total, "list", list);
    }

//    public void save(String id, String user_code, String name, String class_name, String email) {
//        Utils.checkEmpty(user_code, "学号不能为空");
//        Utils.checkEmpty(name, "姓名不能为空");
//        Utils.checkEmpty(class_name, "班级不能为空");
//
//        DBHelper db = new DBHelper();
//
//        if (id != null && !id.isBlank()) {
//            String sql = "update user set user_code=?, name=?, class_name=?, email=? where id=?";
//            db.update(sql, user_code, name, class_name, email, id);
//        } else {
//            String sql = "insert into user (user_code, name, class_name, email, password, registered, role) values (?, ?, ?, ?, null, false, 0)";
//            db.update(sql, user_code, name, class_name, email);
//        }
//    }
//
//    public void delete(String id) {
//        Utils.checkEmpty(id, "id不能为空");
//        DBHelper db = new DBHelper();
//        db.update("delete from user where id = ?", id);
//    }
}

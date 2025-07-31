package com.cmp.biz;


import com.cmp.entity.Student;
import com.cmp.excel.StudentExcel;
import com.cmp.util.DBHelper;
import com.cmp.util.ElasticSearchService;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentBiz {
//    private ElasticSearchService esService = new ElasticSearchService();        // 引入 ElasticSearch 服务

    // 修改查询方法，使用 ElasticSearch 来查询学生信息
//    public Object queryElasticSearch(HttpServletRequest req) {
//        String studentId = req.getParameter("studentId");
//        String name = req.getParameter("name");
//        String className = req.getParameter("className");
//
//        int page = Integer.parseInt(req.getParameter("page"));
//        int size = Integer.parseInt(req.getParameter("rows"));
//
//        try {
//            return esService.searchStudents(studentId, name, className, page, size); // 调用 ElasticSearch 查询
//        } catch (Exception e) {
//            e.printStackTrace();
//            return new Result(0, "查询失败", null);
//        }
//    }


    public Object query(HttpServletRequest req) {
        DBHelper db = new DBHelper();
        String studentId = req.getParameter("studentId");
        String name = req.getParameter("name");
        String className = req.getParameter("className");

        int page = Integer.parseInt(req.getParameter("page"));
        int size = Integer.parseInt(req.getParameter("rows"));

        List<Object> params = new ArrayList<>();
        String where = " where role = 0";

        where += Utils.appendSqlParameter(studentId, " and user_code like concat('%', ?, '%')", params);
        where += Utils.appendSqlParameter(name, " and name like concat('%', ?, '%')", params);
        where += Utils.appendSqlParameter(className, " and class_name like concat('%', ?, '%')", params);

        // 查总数
        String countSql = "select count(*) from user" + where;
        int total = db.count(countSql, params.toArray());

        // 查分页数据
//        String dataSql = "select * from user" + where + " limit ?, ?";
        // 显示标准日期格式
        String dataSql = "select id, user_code, name, class_name, email, registered, " + "DATE_FORMAT(register_time, '%Y-%m-%d %H:%i:%s') AS register_time from user" + where + " limit ?, ?";
        List<Object> pageParams = new ArrayList<>(params);
        pageParams.add((page - 1) * size);
        pageParams.add(size);

        List<?> list = db.query(dataSql, pageParams.toArray());

        return Map.of("total", total, "list", list);
    }




    public Result save(String id,
                       String user_code,
                       String name,
                       String class_name) throws IOException {
        System.out.println("id=" + id + ", user_code=" + user_code + ", name=" + name + ", class_name=" + class_name);


        // ====== 字段校验 ======
        Utils.checkEmpty(user_code, "学号不能为空");
        Utils.checkEmpty(name, "姓名不能为空");
        Utils.checkEmpty(class_name, "班级不能为空");

        Utils.check(!(user_code.length() == 11), "学号必须为 11位");
        Utils.check(name.length() < 2, "姓名不能少于2个字符");

        DBHelper db = new DBHelper();
        // 将新增、编辑、删除操作同时更新到ElasticSearch中
//        ElasticSearchService es = new ElasticSearchService();

        if (id != null && !id.isBlank()) {
            // 编辑模式
            Map<String, Object> existing = db.querySingle("select user_code from user where id = ?", id);
            if (existing == null) return new Result(0, "学生不存在", null);

            // 如果已注册则禁止修改
            if (Boolean.TRUE.equals(existing.get("registered"))) {
                return new Result(0, "用户已注册，不能修改信息", null);
            }

            // 不允许修改学号
            if (!user_code.equals(existing.get("user_code"))) {
                return new Result(0, "禁止修改学号", null);
            }

            // 直接更新，无需校验学号唯一性（因为不能修改学号）
            String sql = "update user set name=?, class_name=? where id=?";
            db.update(sql, name, class_name, id);

            // 同步更新ElasticSearch
//            Student updatedStudent = new Student(user_code, name, class_name);
//            es.updateStudentInES(updatedStudent);

            return new Result(1, "学生信息修改成功", null);
        } else {
            // 新增时才校验学号唯一性
            String checkSql = "select count(*) from user where user_code = ?";
            int exists = db.count(checkSql, user_code);
            Utils.check(exists > 0, "学号已存在，添加失败");

            String sql = "insert into user (user_code, name, class_name, email, password, registered, role) values (?, ?, ?, '', 'placeholder', false, 0)";
            db.update(sql, user_code, name, class_name);

            // 同步新增到 ElasticSearch
//            Student newStudent = new Student(user_code, name, class_name);
//            es.addStudentToES(newStudent);

            return new Result(1, "学生添加成功", null);
        }

    }



    public Result delete(String id) throws IOException {
        Utils.checkEmpty(id, "ID不能为空");

        DBHelper db = new DBHelper();
//        ElasticSearchService es = new ElasticSearchService();


        // 查询用户是否存在
        Map<String, Object> existing = db.querySingle("select registered from user where id = ?", id);
        if (existing == null) {
            return new Result(0, "学生不存在", null);
        }

        // 判断是否已注册
        if (Boolean.TRUE.equals(existing.get("registered"))) {
            return new Result(0, "用户已注册，不能删除", null);
        }


        // 未注册，允许删除
        db.update("delete from user where id = ?", id);

        // 同步删除 ElasticSearch 中的记录
//        es.deleteStudentFromES(id);

        return new Result(1, "删除成功", null);
    }

    // 学生信息的导出（excel）
    public List<StudentExcel> exportExcelData() {
        DBHelper db = new DBHelper();
        String sql = "select user_code, name, class_name, email, registered from user where role = 0";
        List<Map<String, Object>> list = db.query(sql);

        List<StudentExcel> result = new ArrayList<>();
        int index = 1;
        for (Map<String, Object> row : list) {
            StudentExcel s = new StudentExcel();
            s.setIndex(index++);
            s.setStudentId((String) row.get("user_code"));
            s.setName((String) row.get("name"));
            s.setClassName((String) row.get("class_name"));
            s.setEmail((String) row.get("email"));
            Boolean registered = (Boolean) row.get("registered");
            s.setRegisteredText(Boolean.TRUE.equals(registered) ? "已注册" : "未注册");
            result.add(s);
        }
        return result;
    }


    // 学生信息的导入
    public Map<String, Object> importExcelData(List<StudentExcel> list) {
        DBHelper db = new DBHelper();
        List<String> errors = new ArrayList<>();
        int successCount = 0;

        for (int i = 0; i < list.size(); i++) {
            StudentExcel s = list.get(i);
            String rowInfo = "第" + (i + 1) + "行";
            // 忽略整行都为空的情况
            if (s.getStudentId() == null && s.getName() == null && s.getClassName() == null) {
                continue; // 跳过空行
            }


//            System.out.println(s.getStudentId() + s.getName() + s.getClassName());
            // 校验字段
            if (Utils.isEmpty(s.getStudentId()) || Utils.isEmpty(s.getName()) || Utils.isEmpty(s.getClassName())) {
                errors.add(rowInfo + "：学号/姓名/班级不能为空");
                continue;
            }

            if (s.getStudentId().length() != 11) {
                errors.add(rowInfo + "：学号必须为11位");
                continue;
            }

            if (s.getName().length() < 2) {
                errors.add(rowInfo + "：姓名不能少于2个字符");
                continue;
            }

            int count = db.count("select count(*) from user where user_code = ?", s.getStudentId());
            if (count > 0) {
                errors.add(rowInfo + "：学号已存在，跳过导入");
                continue;
            }

            // 添加记录
            db.update("insert into user (user_code, name, class_name, email, password, registered, role) values (?, ?, ?, '', 'placeholder', false, 0)",
                    s.getStudentId(), s.getName(), s.getClassName());

            successCount++;
        }

        return Map.of(
                "code", 1,
                "msg", "导入完成，成功 " + successCount + " 条，失败 " + errors.size() + " 条",
                "errors", errors
        );
    }


    public List<Map<String, Object>> querySendUsers(String keyword) {
        DBHelper db = new DBHelper();
        // 查询已注册的学生中符合学号条件的学生
        String sql = "SELECT id, user_code, name, class_name FROM user WHERE role = 0 AND registered = TRUE AND user_code LIKE concat('%', ?, '%')";

        // 执行查询
        List<Map<String, Object>> resultList = db.query(sql, new Object[]{keyword});

        return resultList;
    }
}

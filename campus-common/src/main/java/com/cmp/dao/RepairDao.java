// RepairDao.java
package com.cmp.dao;

import com.cmp.entity.RepairType;
import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import com.cmp.vo.RepairRequestVO;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class RepairDao {
    /**
     * 拉取报修类型列表
     */
    public List<RepairType> queryTypes() {
        String sql = "SELECT id, name FROM repair_type ORDER BY created_at DESC";
        // 使用泛型 query 方法，自动映射到 RepairType 实体
        DBHelper db = new DBHelper();
        return db.query(sql, RepairType.class);
    }

    /**
     * 插入报修请求，返回自增主键
     */
    public int insertRequest(RepairRequestVO vo) {
        String sql = "INSERT INTO repair_request "
                + "(user_id,type_id,contact_name,contact_phone,campus,location_desc,description,created_at) "
                + "VALUES (?,?,?,?,?,?,?,NOW())";
        DBHelper db = new DBHelper(false);
        try {
            // 2) 插入报修单
            db.update(sql,
                    vo.getUserId(),
                    vo.getTypeId(),
                    vo.getContactName(),
                    vo.getContactPhone(),
                    vo.getCampus(),
                    vo.getLocationDesc(),
                    vo.getDescription()
            );
            // 3) 在同一连接上获取刚插入的自增 ID
            Object idObj = db.getValue("SELECT LAST_INSERT_ID()");
            int reqId = Integer.parseInt(idObj.toString());
            // 4) **提交事务**，释放锁
            db.getConn().commit();
            return reqId;
        } catch (Exception e) {
            try {
                // 5) 若出错，回滚
                db.getConn().rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            throw new RuntimeException("插入报修单时失败", e);
        } finally {
            // 6) 关闭连接
            db.closeConnection();
        }
    }

    /**
     * 插入一条图片记录
     */
    public void insertImage(int requestId, String imageUrl) {
        String sql = "INSERT INTO repair_image(request_id,image_url,uploaded_at) VALUES (?,?,NOW())";
        DBHelper db = new DBHelper();
        db.update(sql, requestId, imageUrl);
    }

    /**
     * 插入一条进度记录
     *
     * @param requestId 报修单 ID
     * @param statusId  状态 ID
     * @param message   进度备注
     */
    public void insertProgress(int requestId, int statusId, String message) {
        String sql = "INSERT INTO repair_progress(request_id, status_id, message, created_at) "
                + "VALUES (?, ?, ?, NOW())";
        new DBHelper().update(sql, requestId, statusId, message);
    }
    /**
     * 分页查询当前用户的报修单（带类型、状态、时间、地点、说明）
     */
    public List<Map<String, Object>> queryListByUser(int userId, int offset, int rows) {
        String sql = ""
                + "SELECT r.id, r.created_at AS createdAt, r.location_desc AS locationDesc, "
                + "r.description, t.name AS typeName, s.name AS statusName "
                + "FROM repair_request r "
                + "JOIN repair_type t   ON r.type_id   = t.id "
                + "JOIN repair_status s ON r.status_id = s.id "
                + " WHERE r.user_id = ? "
                + " ORDER BY r.created_at DESC "
                + " LIMIT ?, ?";
        DBHelper db = new DBHelper();

        return db.query(sql, userId, offset, rows);
    }

    /**
     * 查询某单的进度列表
     */
    public List<Map<String, Object>> queryProgressByReq(int reqId) {
        String sql = ""
                + "SELECT p.status_id AS statusId, s.name AS statusName, p.message, p.created_at AS time "
                + "  FROM repair_progress p "
                + "  JOIN repair_status s ON p.status_id = s.id "
                + " WHERE p.request_id = ? "
                + " ORDER BY p.created_at";
        DBHelper db = new DBHelper();
        // 同样用非泛型 query 拿 Map 列表
        return db.query(sql, reqId);
    }

    /**
     * 查询某单的图片 URL 列表
     */
    public List<String> queryImagesByReq(int requestId) {
        String sql = "SELECT image_url FROM repair_image WHERE request_id = ?";
        DBHelper db = new DBHelper();
        // 1) 拿到 List<Map<String,Object>>
        List<Map<String, Object>> list = db.query(sql, requestId);
        // 2) 提取出 image_url 字符串
        return list.stream()
                .map(m -> (String) m.get("image_url"))
//                .toList();
                .collect(Collectors.toList());
    }


    /**
     * 统计当前用户的报修总数
     */
    public int countByUser(int userId) {
        String sql = "SELECT COUNT(*) cnt FROM repair_request WHERE user_id = ?";
        DBHelper db = new DBHelper();
        Object cnt = db.getValue(sql, userId);
        return Integer.parseInt(cnt.toString());
    }

    /**
     * 查询单条报修详情
     */
    public Map<String, Object> queryRequestById(int reqId) {
        String sql = "SELECT r.id, r.created_at AS createdAt, r.location_desc AS locationDesc, "
                + "r.description, r.contact_name AS contactName, r.contact_phone AS contactPhone, "
                + "CASE r.campus WHEN 0 THEN '红湘校区' ELSE '雨母校区' END AS campusName, "
                + "r.status_id AS statusId, "
                + "t.name AS typeName, s.name AS statusName "
                + "FROM repair_request r "
                + "JOIN repair_type t ON r.type_id = t.id "
                + "JOIN repair_status s ON r.status_id = s.id "
                + "WHERE r.id = ?";
        DBHelper db = new DBHelper();
        return db.querySingle(sql, reqId);
    }

    public List<Map<String, Object>> queryListByAdmin(Integer statusId, Integer typeId, Integer campus, String keyword, int offset, int rows) {
        // 基础查询SQL
        StringBuilder sql = new StringBuilder()
                .append("SELECT r.id, r.created_at AS createdAt, r.location_desc AS locationDesc, ")
                .append("r.description, t.name AS typeName, s.name AS statusName, r.contact_name AS contactName, ")
                .append("CASE r.campus WHEN 0 THEN '红湘校区' WHEN 1 THEN '雨母校区' ELSE '未知校区' END AS campus ")
                .append("FROM repair_request r ")
                .append("JOIN repair_type t ON r.type_id = t.id ")
                .append("JOIN repair_status s ON r.status_id = s.id ")
                .append("WHERE 1=1 ");  // 始终添加的基本条件


        List<Object> params = new ArrayList<>();

        // 只有当条件不为空时才添加条件
        if (statusId != null) {
            sql.append(" AND r.status_id = ?");
            params.add(statusId);
        }
        if (typeId != null) {
            sql.append(" AND r.type_id = ?");
            params.add(typeId);
        }
        if (campus != null) {
            sql.append(" AND r.campus = ?");
            params.add(campus);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND r.location_desc LIKE ?");
            params.add("%" + keyword + "%");
        }

        // 添加排序和分页条件
        sql.append(" ORDER BY r.created_at DESC ")
                .append(" LIMIT ?, ?");
        params.add(offset);  // 添加分页参数
        params.add(rows);

        DBHelper db = new DBHelper();
        return db.query(sql.toString(), params.toArray());
    }

    public int countByAdmin(Integer statusId, Integer typeId, Integer campus, String keyword) {
        // 基础查询SQL
        StringBuilder sql = new StringBuilder()
                .append("SELECT COUNT(*) FROM repair_request r ")
                .append("JOIN repair_type t ON r.type_id = t.id ")
                .append("JOIN repair_status s ON r.status_id = s.id ")
                .append("WHERE 1=1 ");  // 始终添加的基本条件

        List<Object> params = new ArrayList<>();

        // 只有当条件不为空时才添加条件
        if (statusId != null) {
            sql.append(" AND r.status_id = ?");
            params.add(statusId);
        }
        if (typeId != null) {
            sql.append(" AND r.type_id = ?");
            params.add(typeId);
        }
        if (campus != null) {
            sql.append(" AND r.campus = ?");
            params.add(campus);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND r.location_desc LIKE ?");
            params.add("%" + keyword + "%");
        }

        DBHelper db = new DBHelper();
        // 修改这里：当没有参数时传递空数组
        return params.isEmpty() ?
                db.count(sql.toString()) :
                db.count(sql.toString(), params.toArray());
    }



    // 根据报修单 ID 获取指派的维修人员
    public Map<String, Object> queryAssignedStaff(int requestId) {
        String sql = "SELECT rs.id, rs.name, rs.contact " +
                "FROM repair_staff rs " +
                "JOIN repair_request rr ON rs.id = rr.assigned_staff_id " +
                "WHERE rr.id = ?";

        DBHelper db = new DBHelper();
        return db.querySingle(sql, requestId);
    }

    // 获取维修人员（只获取在职人员）
    public List<Map<String, Object>> queryAvailableStaff() {
        String sql = "SELECT id, name FROM repair_staff WHERE status = '1'"; // status = '1' 表示在职
        DBHelper db = new DBHelper();
        return db.query(sql);
    }

    // 更新报修单的维修人员指派，并记录进度
    public void assignRepairStaff(int repairId, int staffId) {
        String sql = "UPDATE repair_request SET assigned_staff_id = ?, status_id = 1 WHERE id = ?";             // 报修单进度更新为已派工
        DBHelper db = new DBHelper();
        db.update(sql, staffId, repairId);

//        // 更新报修进度，插入“已派工”进度记录
//        String progressSql = "INSERT INTO repair_progress (request_id, status_id, message) VALUES (?, 1, ?)";
//        String message = "您的报修已派工给维修人员：" + getStaffName(staffId) + "（电话：" + getStaffContact(staffId) + "），正在等待处理，请保持您的电话畅通。";
//        db.update(progressSql, repairId, message);
    }

    // 重新指派维修人员
    public void reassignRepairStaff(int repairId, int staffId) {
        String sql = "UPDATE repair_request SET assigned_staff_id = ? WHERE id = ?";
        DBHelper db = new DBHelper();
        db.update(sql, staffId, repairId);

        // 更新报修进度，修改维修人员信息
        String progressSql = "UPDATE repair_progress SET message = ? WHERE request_id = ? AND status_id = 1";
        String message = "您的报修已重新指派给维修人员：" + getStaffName(staffId) + "（电话：" + getStaffContact(staffId) + "），正在等待处理，请保持您的电话畅通。";
        db.update(progressSql, message, repairId);
    }

    // 设置报修单状态并记录进度
    public void updateRepairStatus(int repairId, int statusId, String message) {
        String sql = "UPDATE repair_request SET status_id = ? WHERE id = ?";
        DBHelper db = new DBHelper();
        db.update(sql, statusId, repairId);

        // 记录进度
        String progressSql = "INSERT INTO repair_progress (request_id, status_id, message) VALUES (?, ?, ?)";
        db.update(progressSql, repairId, statusId, message);
    }

    // 删除所有报修进度（状态为待处理时）
    public void deleteProgressForPending(int repairId) {
        String sql = "DELETE FROM repair_progress WHERE request_id = ? AND status_id != 0";
        DBHelper db = new DBHelper();
        db.update(sql, repairId);
    }

    // 获取维修人员名称
    public String getStaffName(int staffId) {
        String sql = "SELECT name FROM repair_staff WHERE id = ?";
        DBHelper db = new DBHelper();
        Map<String, Object> staff = db.querySingle(sql, staffId);
        if (staff == null) {
            return "未指派"; // 或返回 null/空字符串，根据业务需求
        }
        return (String) staff.get("name");
    }

    // 获取维修人员联系电话
    public String getStaffContact(int staffId) {
        String sql = "SELECT contact FROM repair_staff WHERE id = ?";
        DBHelper db = new DBHelper();
        Map<String, Object> staff = db.querySingle(sql, staffId);
        return (String) staff.get("contact");
    }

    // 更新报修单状态为待处理，并清空维修人员指派
    public void updateRepairStatusToPending(int repairId) {
        // SQL 查询：更新状态为待处理，并清空维修人员指派
        String sql = "UPDATE repair_request SET status_id = 0, assigned_staff_id = NULL WHERE id = ?";
        DBHelper db = new DBHelper();
        db.update(sql, repairId);
    }

    public Integer getStaffIdByRepairId(int repairId) {
        String sql = "SELECT assigned_staff_id FROM repair_request WHERE id = ?";
        DBHelper db = new DBHelper();
        Map<String, Object> result = db.querySingle(sql, repairId);

        return result != null ? (Integer) result.get("assigned_staff_id") : null;
    }


    // 获取本周所有维修人员的完成报修单数
    public List<Map<String, Object>> getCompletedRepairsThisWeek() {
        String sql = "SELECT rr.assigned_staff_id AS staffId, COUNT(*) AS completedRepairs " +
                "FROM repair_request rr " +
                "WHERE rr.status_id = 3 " +  // 已完成状态
                "AND YEARWEEK(rr.updated_at, 1) = YEARWEEK(CURDATE(), 1) " +  // 获取当前周
                "GROUP BY rr.assigned_staff_id";
        DBHelper db = new DBHelper();
        return db.query(sql);
    }

    // 获取历史某周所有维修人员的完成报修单数
    public List<Map<String, Object>> getCompletedRepairsByWeek(int year, int week) {
        String sql = "SELECT rr.assigned_staff_id AS staffId, COUNT(*) AS completedRepairs " +
                "FROM repair_request rr " +
                "WHERE rr.status_id = 3 " +  // 已完成状态
                "AND YEARWEEK(rr.updated_at, 1) = ? " +  // 获取当前周
                "GROUP BY rr.assigned_staff_id";
        DBHelper db = new DBHelper();
        return db.query(sql, year * 100 + week);
    }

    // 获取总所有维修人员的完成报修单数
    public List<Map<String, Object>> getCompletedRepairs() {
        String sql = "SELECT rr.assigned_staff_id AS staffId, COUNT(*) AS completedRepairs " +
                "FROM repair_request rr " +
                "WHERE rr.status_id = 3 " +  // 已完成状态
                "GROUP BY rr.assigned_staff_id";
        DBHelper db = new DBHelper();
        return db.query(sql);
    }

    // 获取今日报修数量
    public int getTodayRepairs() {
        String sql = "SELECT COUNT(*) FROM repair_request WHERE DATE(created_at) = CURDATE()";
        DBHelper db = new DBHelper();
        return db.count(sql);
    }

    // 获取总报修数量
    public int getTotalRepairs() {
        String sql = "SELECT COUNT(*) FROM repair_request";
        DBHelper db = new DBHelper();
        return db.count(sql);
    }

    public Map<String, Integer> getRepairStatusCounts() {
        String sql = "SELECT s.name AS statusName, COUNT(*) AS count FROM repair_request r " +
                "JOIN repair_status s ON r.status_id = s.id GROUP BY r.status_id";
        DBHelper db = new DBHelper();

        // 执行查询
        List<Map<String, Object>> result = db.query(sql);

        // 创建一个 Map 来存储结果
        Map<String, Integer> statusCounts = new HashMap<>();

        // 初始化所有状态的值为 0
        statusCounts.put("待处理", 0);
        statusCounts.put("已派工", 0);
        statusCounts.put("处理中", 0);
        statusCounts.put("已完成", 0);

        // 遍历查询结果并填充 statusCounts
        for (Map<String, Object> row : result) {
            String statusName = (String) row.get("statusName");  // 获取状态名称
            Long count = (Long) row.get("count");  // 获取报修数量，注意这里是 Long 类型
            statusCounts.put(statusName, count.intValue());  // 使用 Long 的 intValue() 方法转换成 Integer
        }

        // 返回 Map
        return statusCounts;
    }


    public int getUserRepairCounts(int userId) {
        String sql = "SELECT COUNT(*) FROM repair_request WHERE DATE(created_at) = CURDATE() AND user_id = ?";
        DBHelper db = new DBHelper();

        try {
            Object result = db.count(sql, userId);
            if (result != null) {
                return Integer.parseInt(result.toString());
            }
            return 0;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching registered days from the database", e);
        }
    }
}

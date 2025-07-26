// RepairDao.java
package com.cmp.dao;

import com.cmp.entity.RepairType;
import com.cmp.util.DBHelper;
import com.cmp.vo.RepairRequestVO;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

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
        // ↓ 注意：这里用非泛型 query，直接拿 List<Map<String,Object>>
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
                .toList();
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



}

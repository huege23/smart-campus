// RepairDao.java
package com.cmp.dao;

import com.cmp.entity.RepairType;
import com.cmp.util.DBHelper;
import com.cmp.vo.RepairRequestVO;

import java.sql.SQLException;
import java.util.List;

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
}

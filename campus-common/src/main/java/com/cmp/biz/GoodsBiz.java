package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;

import java.util.List;

public class GoodsBiz {
    public void audit(List<Integer> goodid, Integer status) {
        for(int id : goodid) {
            String sql;
            if (status == 1) { // 审核通过，设置为在售状态
                sql = "UPDATE goods SET status = 1, audit_status = ? WHERE id = ?";
            } else { // 审核拒绝，设置为未上架状态
                sql = "UPDATE goods SET status = 2, audit_status = ? WHERE id = ?";
            }
            DBHelper db = new DBHelper();
            db.update(sql, status, id);
        }
    }


    public void withdraw(int goodid){
        String sql = "update goods set status = 2, audit_status = 0 where id = ?";
        DBHelper db = new DBHelper();
        db.update(sql, goodid);
    }


    public void release(String title,
                        String description,
                        String price,
                        int category_id,
                        int seller_id,
                        String images) {

        String sql = "INSERT INTO goods(title, description, price, category_id, seller_id, images,status) " +
                "VALUES(?, ?, ?, ?, ?, ?,2)";

        DBHelper db = new DBHelper();
        db.update(sql, title, description, price, category_id, seller_id, images);
    }


    public boolean isFollowing(int follower, int followed){
        String sql = "SELECT * FROM user_follow WHERE follower_user_id = ? AND followed_user_id = ?";
        DBHelper db = new DBHelper();
        int row = db.count1(sql, follower, followed);
        if(row > 0){
            return true;
        }else{
            return false;
        }
    }

    public void addFollow(int follower, int followed){
        DBHelper db = new DBHelper();
        String checkSql = "SELECT * FROM user_follow WHERE follower_user_id = ? AND followed_user_id = ?";
        if(db.count1(checkSql, follower, followed) <= 0){
            String sql = "INSERT INTO user_follow (follower_user_id, followed_user_id) VALUES(?, ?)";
            db.update(sql, follower, followed);
        }
    }

    public void removeFollow(int follower, int followed){
        String sql = "DELETE FROM user_follow WHERE follower_user_id = ? AND followed_user_id = ?";
        DBHelper db = new DBHelper();
        db.update(sql, follower, followed);
    }

    // 获取今日发布闲置物品的数量
    public int getUsedGoodsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM goods WHERE seller_id = ? AND DATE(created_at) = CURDATE()";
        DBHelper db = new DBHelper();
        return db.count(sql, userId);
    }
}


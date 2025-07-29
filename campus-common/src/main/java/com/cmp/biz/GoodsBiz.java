package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.SessionUtils;

import java.util.List;

public class GoodsBiz {
    public void audit(List<Integer> goodid, Integer status){
        for(int id : goodid) {
            String sql = "UPDATE goods SET status = audit_status, audit_status = ? WHERE id = ?";
            DBHelper db = new DBHelper();
            db.update(sql, status, id);
        }
    }

    public void withdraw(int goodid){
            String sql = "update goods set status = 0, audit_status = 0 where id = ?";
            DBHelper db = new DBHelper();
            db.update(sql, goodid);
        }

    public void release(String title,
                        String description,
                        String price,
                        int category,
                        int seller_id,
                        List<Object> images) {
        // 将图片列表转换为逗号分隔的字符串
        String imagesString = convert(images);
        String sql = "INSERT INTO goods(title, description, price, category_id, seller_id, images) " +
                "VALUES(?, ?, ?, ?, ?, ?)";

        DBHelper db = new DBHelper();
        db.update(sql, title, description, price, category, seller_id, imagesString);
    }

    private String convert(List<Object> images) {
        if (images == null || images.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (Object img : images) {
            if (img != null) {
                if (sb.length() > 0) {
                    sb.append(",");
                }
                sb.append(img.toString());
            }
        }
        return sb.toString();
    }
}

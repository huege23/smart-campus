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
    }

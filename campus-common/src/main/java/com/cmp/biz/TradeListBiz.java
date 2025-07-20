package com.cmp.biz;

import com.cmp.util.DBHelper;

public class TradeListBiz {

    public int updateStatus(String id, String status){
        DBHelper db = new DBHelper();
        String sql = "update trade_category set status = ? where id = ?";
        return db.update(sql, status, id);
    }

}

package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import com.cmp.vo.Result;

public class TradeListBiz {

    public int updateStatus(String id, String status){
        DBHelper db = new DBHelper();
        String sql = "update trade_category set status = ? where id = ?";
        return db.update(sql, status, id);
    }

    public void delete(String tid, String count){
        DBHelper db = new DBHelper();
        Utils.checkEmpty(tid, "被删除的商品类别编号不能为空");
        int icount = Integer.parseInt(count);
        String sql = "delete from trade_category where id = ? and item_count=0";
        db.update(sql, tid);
    }

    public void save(String id,
                     String pname,
                     String cname,
                     String status,
                     String created_at){
        String sql = "select * from trade_category where pname = ? and cname = ?";
        DBHelper db = new DBHelper();
        //该id不为空说明是修改，除了和自己一样，不能改成和其他类别一样
        //当id不为空说明是新增，虽然id有变化，但是也不能和已经存在的两级类别一样
        if(id != null && !id.isBlank()){
            sql += " and id != "+id;
        }
        Utils.check(db.count1(sql,pname,cname)>0,"该商品两级类别均已存在");
        Utils.checkEmpty(pname, "请填写商品大类");
        Utils.checkEmpty(cname, "请填写商品小类");
        Utils.checkEmpty(status, "请选择在架状态");
        if(id !=null && !id.isBlank()){
            sql = "update trade_category set pname = ?,cname = ?,status = ?,created_at=? where id = ?";
            db.update(sql,pname,cname,status,created_at,id);
        }else{
            sql = "insert into trade_category(id, pname, cname, status, created_at) values(default, ?, ?, ?, ?)";
            db.update(sql, pname, cname, status, created_at);
        }
    }
}

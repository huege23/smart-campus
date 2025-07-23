package com.cmp.biz;

import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import com.cmp.vo.Result;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TradeListBiz {

    public int updateStatus(String id, String status){
        DBHelper db = new DBHelper();
        String sql = "update trade_category set status = ? where id = ?";
        return db.update(sql, status, id);
    }

    public void delete(String tid){
        DBHelper db = new DBHelper();
        String sql = "delete from trade_category where id = ? and item_count=0";
        db.update(sql, tid);
    }

    public void save(String id,
                     String pname,
                     String cname,
                     String status,
                     String created_at){
        Utils.checkEmpty(pname, "请填写商品大类");
        Utils.checkEmpty(cname, "请填写商品小类");
        Utils.checkEmpty(status, "请选择在架状态");
        String sql = "select * from trade_category where pname = ? and cname = ?";
        DBHelper db = new DBHelper();
        //该id不为空说明是修改，除了和自己一样，不能改成和其他类别一样
        //当id不为空说明是新增，虽然id有变化，但是也不能和已经存在的两级类别一样
        if(id != null && !id.isBlank()){
            sql += " and id != "+id;
        }
        Utils.check(db.count1(sql,pname,cname)>0,"该商品两级类别均已存在");
        if(id !=null && !id.isBlank()){
            sql = "update trade_category set pname = ?,cname = ?,status = ?,created_at=? where id = ?";
            db.update(sql,pname,cname,status,created_at,id);
        }else{
            sql = "insert into trade_category(id, pname, cname, status, created_at) values(default, ?, ?, ?, ?)";
            db.update(sql, pname, cname, status, created_at);
        }
    }

    public Result batchDelete(String[] ids){
        DBHelper db = new DBHelper();
        int success = 0;
        StringBuilder errorMsg = new StringBuilder();
        List<Integer> successIds = new ArrayList<>();
        for(String i : ids){
            int id = Integer.parseInt(i);
            String sql = "select * from trade_category where id = ? and item_count > 0";
            if(db.count1(sql, id)>0) {
                errorMsg.append("\n").append("ID: ").append(id).append(" 下有商品不可删除");
                continue;
            }
            sql = "delete from trade_category where id = ? and item_count = 0";
            if(db.update(sql, id)>0){
                successIds.add(id);
                success ++;
            }
        }
        if(success == ids.length){
            return new Result(1,"成功删除"+success+"条记录",successIds);
        }else{
            return new Result(0,"成功删除："+success+"条记录，其他记录删除失败的原因："+errorMsg,successIds);
        }
    }
}

package com.cmp.servlet;

import com.cmp.biz.TradeListBiz;
import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;
import java.util.Map;


@WebServlet("/admin/tradelist/*")
public class TradeListServlet extends BaseServlet {
    DBHelper db = new DBHelper();
    public Object query(
            HttpServletRequest req, HttpServletResponse resp){

        Utils.SqlBuilder sql = Utils.buildSql("select * from trade_category where 1=1");
        //获取分页参数page和row
        String page = req.getParameter("page");
        String rows = req.getParameter("rows");
        int ipage = Integer.parseInt(page);
        int row = Integer.parseInt(rows);
        int begin = (ipage - 1) * row;
        // 查询总记录数

        int total = db.count1(sql.getSql());
        System.out.println("begin"+begin+"row"+row+"total"+total);
        sql.append(begin, " limit ?");
        sql.append(row, ",?");
        List<?> data = db.query(sql.getSql(), sql.getParams());
        return Map.of("total", total, "data", data);

    }

    /**
     * 更新商品在架状态
     */
    private TradeListBiz tz = new TradeListBiz();
    public Result updateStatus(
            HttpServletRequest req, HttpServletResponse resp){
        String id = req.getParameter("id");
        String status = req.getParameter("status");
        int count = tz.updateStatus(id, status);
        if(count > 0) {
            String tips = "1".equals(status) ? "商品类别已上架" : "商品类别已下架";
            return new Result(1, tips, null);
        } else {
            return new Result(0, "状态更新失败", null);
        }
    }

    // 获取所有大类
    public List<Map<String,Object>> parent() {

        return db.query("select distinct pname as name from trade_category");
    }

    // 根据大类获取对应小类
    public List<Map<String,Object>> child(String pname) {
        return db.query("select cname as name from trade_category where pname = ?", pname);
    }

    /**
     * 多条件组明晰查询
     * @param req
     * @param resp
     * @return
     */
    public List<Map<String,Object>> search(
            HttpServletRequest req, HttpServletResponse resp) {
        String pnames = req.getParameter("pnames");
        String cnames = req.getParameter("cnames");
        String status = req.getParameter("status");
        Utils.SqlBuilder sql = Utils.buildSql("select * from trade_category where 1=1");
        if (!Utils.isEmpty(cnames)) {
            // 优先按小类名称查询
            sql.append(cnames," and cname in (?)");
        } else if (!Utils.isEmpty(pnames)) {
            // 按大类名称查询
            sql.append(pnames," and pname in (?)");
        }
        if (!Utils.isEmpty(status)) {
            sql.append(status," and status = ?");
        }
        return db.query(sql.toString());
    }
}

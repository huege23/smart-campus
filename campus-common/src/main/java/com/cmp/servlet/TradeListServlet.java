package com.cmp.servlet;

import com.cmp.biz.TradeListBiz;
import com.cmp.util.DBHelper;
import com.cmp.util.Utils;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.*;


@WebServlet("/admin/tradelist/*")
public class TradeListServlet extends BaseServlet {

    public Object query(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        StringBuilder sql = new StringBuilder(
                "SELECT tc.id, tc.pname, tc.cname, " +
                        "(SELECT COUNT(*) FROM goods g WHERE g.category_id = tc.id AND g.status = 1) AS item_count, " +
                        "tc.status, DATE_FORMAT(tc.created_at, '%Y-%m-%d %H:%i:%s') AS created_at " +
                        "FROM trade_category tc WHERE 1=1"
        );
        String pnames = req.getParameter("pnames");
        String cnames = req.getParameter("cnames");
        String status = req.getParameter("status");

        // 获取分页参数
        int ipage = Integer.parseInt(req.getParameter("page"));
        int irow = Integer.parseInt(req.getParameter("rows"));
        int begin = (ipage - 1) * irow;

        // 参数列表
        List<Object> params = new ArrayList<>();

        // 处理小类查询条件
        if (!Utils.isEmpty(cnames)) {
            String[] cnameArr = cnames.split(",");
            String placeholders = String.join(",", Collections.nCopies(cnameArr.length, "?"));

            sql.append(" and cname in (").append(placeholders).append(")");
            for (String cname : cnameArr) {
                params.add(cname.trim());
            }
        }
        // 处理大类查询条件（如果没有小类条件）
        else if (!Utils.isEmpty(pnames)) {
            String[] pnameArr = pnames.split(",");
            String placeholders = String.join(",", Collections.nCopies(pnameArr.length, "?"));

            sql.append(" and pname in (").append(placeholders).append(")");
            for (String pname : pnameArr) {
                params.add(pname.trim());
            }
        }

        // 处理状态条件
        if (!Utils.isEmpty(status)) {
            sql.append(" and status = ?");
            params.add(Integer.parseInt(status));
        }
        int total = db.count1(sql.toString(),params.toArray());
        // 添加分页
        sql.append(" limit ?, ?");
        params.add(begin);
        params.add(irow);

        // 执行查询
        List<?> data = db.query(sql.toString(), params.toArray());
        return Map.of("total", total, "data", data);
    }


    public Object tree(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String sql = "select id, pname, cname from trade_category where status = 1 order by id";
        List<Map<String, Object>> rawData = db.query(sql);

        Map<String, List<Map<String, String>>> treeMap = new LinkedHashMap<>();
        for (Map<String, Object> row : rawData) {
            String pname = row.get("pname").toString();
            String cname = row.get("cname").toString();
            String id = row.get("id").toString();
            treeMap.computeIfAbsent(pname, k -> new ArrayList<>())
                    .add(Map.of("label", cname,"id",id));
        }
        //再转成前端能接收的格式
        List<Map<String, Object>> treeData = new ArrayList<>();
        treeMap.forEach((pname, children) -> {
            treeData.add(Map.of(
                    "label", pname,
                    "children", children
            ));
        });

        return Map.of("data", treeData);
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
    public List<Map<String,Object>> doParent(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        // 返回的Map中有"name"字段，与前端option的:value="item.name"对应
        return db.query("select distinct pname from trade_category");
    }

    // 根据多个大类获取对应小类
    public List<Map<String,Object>> doChild(HttpServletRequest req, HttpServletResponse resp) {
        DBHelper db = new DBHelper();
        String pnames = req.getParameter("pnames"); // 接收逗号分隔的大类名称
        String[] pnameArray = pnames.split(",");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pnameArray.length; i++) {
            if (i > 0) {sb.append(",");}
            sb.append("?");
        }
        String placeholders = sb.toString();
        // 构建IN查询
        String sql = "select cname from trade_category where pname in (" + placeholders + ")";
        return db.query(sql, (Object[]) pnameArray);
    }

    public Result del(
            HttpServletRequest req, HttpServletResponse resp){
        String id = req.getParameter("id");
        String count = req.getParameter("count");
        Utils.checkEmpty(id, "被删除的商品类别编号不能为空");
        if(Integer.parseInt(count)>0) {
            return new Result(0, "该商品类别下有商品不可删除", null);
        }
        tz.delete(id);
        return new Result(1, "商品类别删除成功", null);
    }

    public Result save(
            HttpServletRequest req, HttpServletResponse resp){

        String id = req.getParameter("id");
        String pname = req.getParameter("pname");
        String cname = req.getParameter("cname");
        String status = req.getParameter("status");

        tz.save(id,pname,cname,status);
        String successMessage = (id != null && !id.trim().isEmpty()) ? pname+"-"+cname+"修改成功" : pname+"-"+cname+"添加成功";
        return new Result(1, successMessage, null);
    }

    public Result batchDel(HttpServletRequest req, HttpServletResponse resp) {
        String idsParam = req.getParameter("ids");
        String[] ids = idsParam.split(",");
        return tz.batchDelete(ids);
    }
}

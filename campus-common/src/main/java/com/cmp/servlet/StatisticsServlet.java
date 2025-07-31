package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.biz.UserBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/admin/statistics/*")  // 映射到此路径
public class StatisticsServlet extends BaseServlet {

    private UserBiz userBiz = new UserBiz();  // 业务层实例
    private RepairBiz repairBiz = new RepairBiz();

    /**
     * 获取用户统计信息
     * 当请求路径为 /admin/users/statistics 时，自动调用此方法
     */
    public Object getUserStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> stats = userBiz.getUserStatistics();  // 获取用户统计数据
        return new Result(1, stats);  // 返回封装好的成功结果
    }

    // 处理获取报修统计的请求
    public Object getRepairStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            Map<String, Object> statistics = repairBiz.getRepairStatistics();
            return new Result(1, statistics);
        } catch (Exception e) {
            e.printStackTrace();
            return new Result(0, "获取报修统计数据失败");  // 返回失败的结果
        }
    }
}

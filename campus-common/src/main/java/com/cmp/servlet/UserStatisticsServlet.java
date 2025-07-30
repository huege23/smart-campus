package com.cmp.servlet;

import com.cmp.biz.UserBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet("/admin/statistics/*")  // 映射到此路径
public class UserStatisticsServlet extends BaseServlet {

    private UserBiz userBiz = new UserBiz();  // 业务层实例

    /**
     * 获取用户统计信息
     * 当请求路径为 /admin/users/statistics 时，自动调用此方法
     */
    public Object getStatistics(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Map<String, Object> stats = userBiz.getUserStatistics();  // 获取用户统计数据
        return new Result(1, stats);  // 返回封装好的成功结果
    }
}

package com.cmp.servlet;

import com.cmp.biz.RepairBiz;
import com.cmp.util.RedisService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/admin/ranking/*")
public class RankingServlet extends BaseServlet {
    private final RedisService redisService = new RedisService();

    // GET /admin/ranking → 获取维修人员的实时完成排名
    public Object getTopRepairStaff(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        int limit = Integer.parseInt(req.getParameter("limit")); // 获取排名前多少名
        List<Map<String, Object>> topStaff = redisService.getTopRepairStaff(limit); // 获取带姓名的排名

        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", topStaff);

        return result;
    }

}


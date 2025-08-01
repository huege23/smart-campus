package com.cmp.servlet;

import com.cmp.biz.StudentBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;


@WebServlet("/admin/users/*")
public class StudentServlet extends BaseServlet {

    private StudentBiz biz = new StudentBiz();

    public Object query(HttpServletRequest req, HttpServletResponse resp) {
        return biz.query(req);
        // 使用 ElasticSearch 查询
//        return biz.queryElasticSearch(req);
    }

    // 保存学生（新增或编辑）
    public Object save(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");
        String user_code = req.getParameter("studentId");
        String name = req.getParameter("name");
        String class_name = req.getParameter("className");

        // 调用统一封装的 save 方法（更严谨）
        return biz.save(id, user_code, name, class_name);
    }


    public Result delete(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = req.getParameter("id");
        return biz.delete(id);
    }


    public Object querySendUsers(HttpServletRequest req, HttpServletResponse resp) {
        String keyword = req.getParameter("keyword");  // 学号关键字
        return biz.querySendUsers(keyword);  // 查询学生方法，返回符合条件的学生列表
    }


}

package com.cmp.servlet;

import com.cmp.biz.StudentBiz;
import com.cmp.vo.Result;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;


@WebServlet("/user/*")
public class StudentServlet extends BaseServlet {

    private StudentBiz biz = new StudentBiz();

    public Object query(HttpServletRequest req, HttpServletResponse resp) {
        return biz.query(req);
    }

//    public Result save(HttpServletRequest req, HttpServletResponse resp) {
//        String id = req.getParameter("id");
//        String user_code = req.getParameter("studentId");
//        String name = req.getParameter("name");
//        String class_name = req.getParameter("className");
//        String email = req.getParameter("email");
//        String registered = req.getParameter("registered");
//
//        biz.save(id, user_code, name, class_name, email);
//        return new Result(1, "保存成功", null);
//    }
//
//    public Result delete(HttpServletRequest req, HttpServletResponse resp) {
//        String id = req.getParameter("id");
//        biz.delete(id);
//        return new Result(1, "删除成功", null);
//    }
}

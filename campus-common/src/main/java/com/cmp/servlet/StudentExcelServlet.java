package com.cmp.servlet;

import com.alibaba.excel.EasyExcel;
import com.cmp.biz.StudentBiz;
import com.cmp.excel.StudentExcel;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;


@WebServlet("/admin/students/*")
@MultipartConfig
public class StudentExcelServlet extends ExcelServlet<StudentExcel> {

    private final StudentBiz studentBiz = new StudentBiz();

    @Override
    protected List<StudentExcel> getExportData(HttpServletRequest req) {
        return studentBiz.exportExcelData();
    }

    @Override
    protected void handleImport(List<StudentExcel> list, HttpServletRequest req) {
        studentBiz.importExcelData(list);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getPathInfo();
        if ("/export".equals(path)) {
            doExport(req, resp, StudentExcel.class);
        } else if ("/template".equals(path)) {
            // 下载一个只有表头（比如“学号”、“姓名”）的空 Excel 模板，用于指导用户填表。
            doDownloadTemplate(resp, StudentExcel.class);
        }
    }

//    @Override
//    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
//        String path = req.getPathInfo();
//        if ("/import".equals(path)) {
//            doImport(req, resp, StudentExcel.class);
//        }
//    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String path = req.getPathInfo();
        if ("/import".equals(path)) {
            Part file = req.getPart("file");
            //  自己处理上传和响应
            InputStream inputStream = file.getInputStream();
            List<StudentExcel> list = EasyExcel.read(inputStream)
                    .head(StudentExcel.class)
                    .sheet()
                    .doReadSync();
            System.out.println("读取结果：");
            for (StudentExcel s : list) {
                System.out.println(s);
            }

            // 调用 biz 导入并获取返回 map
            Map<String, Object> result = studentBiz.importExcelData(list);

            // 返回 JSON 给前端
            resp.setContentType("application/json;charset=utf-8");
            // 响应 JSON 给前端
            resp.getWriter().write(new ObjectMapper().writeValueAsString(result));
        }
    }

}

package com.cmp.servlet;

import com.alibaba.excel.EasyExcel;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.List;


/**
 * 抽象通用 Excel 导入导出 Servlet
 * @param <T> 绑定的 Excel 模型类
 */
public abstract class ExcelServlet<T> extends HttpServlet {

    /**
     * 获取导出的数据（由子类实现）
     */
    protected abstract List<T> getExportData(HttpServletRequest req);

    /**
     * 处理导入的数据（由子类实现）
     */
    protected abstract void handleImport(List<T> data, HttpServletRequest req);

    /**
     * 下载模板（可选）
     */
    protected List<T> getTemplateData() {
        return List.of();  // 可由子类返回模板数据
    }

    /**
     * 导出接口
     */
    protected void doExport(HttpServletRequest req, HttpServletResponse resp, Class<T> clazz) throws IOException {
        List<T> list = getExportData(req);

        resp.setContentType("application/vnd.ms-excel");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("export", "UTF-8").replaceAll("\\+", "%20");
        resp.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        EasyExcel.write(resp.getOutputStream(), clazz).sheet("Sheet1").doWrite(list);
    }

    /**
     * 导入接口
     */
    protected void doImport(HttpServletRequest req, HttpServletResponse resp, Class<T> clazz) throws IOException {
        InputStream inputStream = req.getInputStream();
        List<T> list = EasyExcel.read(inputStream)
                .head(clazz)
                .sheet()
                .doReadSync();
        handleImport(list, req);
        resp.getWriter().write("{\"code\":1,\"msg\":\"导入成功\"}");
    }

    /**
     * 下载模板接口
     */
    protected void doDownloadTemplate(HttpServletResponse resp, Class<T> clazz) throws IOException {
        List<T> template = getTemplateData();

        resp.setContentType("application/vnd.ms-excel");
        resp.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("template", "UTF-8").replaceAll("\\+", "%20");
        resp.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");

        EasyExcel.write(resp.getOutputStream(), clazz).sheet("模板").doWrite(template);
    }
}

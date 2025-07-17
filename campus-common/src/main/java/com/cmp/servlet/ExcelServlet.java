package com.cmp.servlet;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.VerticalAlignment;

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
        // 设置响应头，告诉浏览器下载文件
        String fileName = URLEncoder.encode("export", "UTF-8").replaceAll("\\+", "%20");
        resp.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        // EasyExcel 写入数据到响应流
        //  EasyExcel.write(resp.getOutputStream(), clazz).sheet("Sheet1").doWrite(list);

        // 样式定义
        HorizontalCellStyleStrategy styleStrategy = new HorizontalCellStyleStrategy(
                // 表头样式
                headStyle(),
                // 内容样式
                contentStyle()
        );

        // 写出并设置样式
        EasyExcel.write(resp.getOutputStream(), clazz)
                .registerWriteHandler(styleStrategy)
                .sheet("Sheet1")
                .doWrite(list);
    }

    /**
     * 导入接口
     */
    protected void doImport(HttpServletRequest req, HttpServletResponse resp, Class<T> clazz) throws IOException {
        // 后端读取请求体中的 Excel 二进制流
        InputStream inputStream = req.getInputStream();
        // EasyExcel 解析为 Java 对象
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

    private WriteCellStyle headStyle() {
        WriteCellStyle style = new WriteCellStyle();
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 12);
        font.setBold(false);
        style.setWriteFont(font);

        return style;
    }

    private WriteCellStyle contentStyle() {
        WriteCellStyle style = new WriteCellStyle();
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);

        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 12);
        style.setWriteFont(font);

        return style;
    }

}

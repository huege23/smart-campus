package com.cmp.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.FileInputStream;
import java.io.IOException;


// /upload/bg.jpg => D:\About JAVA/upload\bg.jpg
// /upload/user/page/a.png => D:\About JAVA/upload/user\page\a.png
@WebServlet("/upload/*")
public class LoadUploadFileServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        // 获取请求的URI
        String requestURI = req.getRequestURI();
        // 获取上下文路径
        String contextPath = req.getServletContext().getContextPath();
        System.out.println("contextPath = " + contextPath);
        System.out.println("requestURI = " + requestURI);
        // 截取出文件的相对路径部分（即 bg.jpg），忽略掉上下文路径和 /upload 这一部分。
        String path = requestURI.substring((contextPath + "/upload").length());
        // 服务器中实际存储文件的完整路径
        String dispPath = UploadServlet.uploadDir + path;
        // 读取文件
        ServletOutputStream out = resp.getOutputStream();
        // 获取文件的MIME类型
        String mimeType = req.getServletContext().getMimeType(dispPath);
        // 如果没有指定MIME类型，那么默认使用application/octet-stream
        resp.setContentType(mimeType);
        System.out.println("dispPath = " + dispPath);
        System.out.println("mimeType = " + mimeType);

        // try(...)表示在try结束后自动关闭的资源
        // out为什么不要关闭？因为out是从resp中获取的，resp是由服务器创建的，服务器会自动关闭
        try (FileInputStream fis = new FileInputStream(dispPath)) {
            byte[] buf = new byte[1024];
            // count表示实际读取的字节数
            int count;
            while ((count = fis.read(buf)) > 0) {
                out.write(buf, 0, count);
            }
        }
    }

}
// 使用 FileInputStream 和缓冲区逐步读取文件并通过响应流发送数据，避免一次性加载大文件导致内存不足或性能问题。


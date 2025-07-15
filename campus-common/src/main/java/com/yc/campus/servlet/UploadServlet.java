
package com.yc.campus.servlet;

import com.google.gson.Gson;
import com.yc.campus.vo.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@WebServlet("/upload")
// 指定该Servlet支持文件上传
// location: 上传文件的保存目录
// maxFileSize: 单个文件的最大大小
// maxRequestSize: 整个请求的最大大小
// fileSizeThreshold: 超过该大小的文件会被写入磁盘，否则保存在内存中
// 单位都是字节
// 注意：如果不指定这些参数，那么默认值都是-1，即不限制
@MultipartConfig(maxFileSize = 1024 * 1024 * 1,
        maxRequestSize = 1024 * 1024 * 10,
        fileSizeThreshold = 1024 * 1024 * 5)
public class UploadServlet extends HttpServlet {
    // 上传文件的保存目录
    public static String uploadDir = "";
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Gson gson = new Gson();
        resp.setContentType("application/json;charset=utf-8");
        // 获取上传的文件
        try {
            Part part = req.getPart("file");
            // 获取文件名
            String fileName = part.getSubmittedFileName();
            // String prefix = fileName.substring(0,fileName.lastIndexOf("."));
            String suffix = fileName.substring(fileName.lastIndexOf("."));
            // 随机生产前缀   随机数 X， 时间戳 X，  UUID，  雪花算法
            String prefix = UUID.randomUUID().toString().replace("-", "");
            fileName = prefix + suffix;
            // File.separator: 文件分隔符
            String filePath = uploadDir + File.separator + fileName;
//            File file = new File(filePath);
//            if (file.exists()) {
//                gson.toJson(new Result(0, "文件已存在", null), resp.getWriter());
//                return;
//            }
            // 保存文件
            part.write(filePath);
//            获取HTTP响应的输出流，用于向客户端返回数据
            gson.toJson(new Result(1, "文件上传成功", fileName), resp.getWriter());
        } catch (Exception e) {
            e.printStackTrace();
            gson.toJson(new Result(-1, "文件上传失败", null), resp.getWriter());
        }
        // 获取session
        req.getSession();
        // 获取application 应用程序上下文
        req.getServletContext();
        this.getServletContext();
    }

    @Override
    public void init() throws ServletException {
        // 创建上传文件的保存目录
        File dir = new File(uploadDir);
        if (dir.exists() == false) {
            dir.mkdirs();  // 创建多级目录
//            dir.mkdir();   // 创建单级目录
        }
    }
}

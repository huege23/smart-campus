package com.cmp.servlet;
import com.cmp.util.DBHelper;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@WebListener
public class AppListener implements ServletContextListener {
    public void contextInitialized(ServletContextEvent sce) {
        //当Web应用启动时 会自动调用改方法
        //可以在该方法中 初始化一些数据 如连接数据库 加载配置文件等
        ServletContext application = sce.getServletContext();
        Properties prop= new Properties();
        try (InputStream in = application.getResourceAsStream("/WEB-INF/config.properties");){
            prop.load(in);
            System.out.println("prop = " + prop);
        } catch (IOException e) {
            throw new RuntimeException("读取配置文件错误：/WEB-INF/config.properties",e);
        }
        UploadServlet.uploadDir = prop.getProperty("upload.path");
        DBHelper.init(
                prop.getProperty("jdbc.driver"),
                prop.getProperty("jdbc.url"),
                prop.getProperty("jdbc.username"),
                prop.getProperty("jdbc.password"));
    }
}

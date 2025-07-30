package com.cmp.servlet;
import com.cmp.biz.RepairBiz;
import com.cmp.util.DBHelper;
import com.cmp.util.ScheduledTask;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

@WebListener
public class AppListener implements ServletContextListener {
    private ScheduledTask scheduledTask;

    @Override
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

        // 应用启动时初始化定时任务
        scheduledTask = new ScheduledTask();
        scheduledTask.start(); // 启动每周的定时任务


        System.out.println("Scheduled Task started");
    }



    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        // 清理定时任务资源，并关闭线程池
        if (scheduledTask != null) {
            // 如果 ScheduledTask 使用了线程池，确保线程池在应用关闭时被正确关闭
            scheduledTask.shutdown(); // 假设你已经在 ScheduledTask 中增加了一个 shutdown() 方法来关闭线程池
            scheduledTask = null;
            System.out.println("Scheduled Task stopped");
        }
    }

}

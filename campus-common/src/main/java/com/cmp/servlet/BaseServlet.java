package com.cmp.servlet;

import com.cmp.util.Utils;
import com.google.gson.Gson;
import com.cmp.biz.BizException;
import com.cmp.vo.Result;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 封装基础Servlet
 * BookServlet extends BaseServlet
 * 定义统一地址
 * 查询图书： book/query
 * 新增图书： book/add
 * 修改图书： book/mod
 * 删除图书： book/del
 * 将相关的业务方法定义在一个Servlet中
 * 一个Servlet可以处理多个请求，减少代码量
 * BaseServlet还可以将一些通用的操作封装起来 例如：
 * 字符集的设置，响应内容的设置，自动将结果转为json
 *
 *
 * 实际工作流程示例
 * 假设访问 /book/query：
 * 浏览器请求到达 BookServlet（继承自 BaseServlet）
 * BaseServlet 解析 URL，提取 query 作为方法名
 * 通过反射找到 query(HttpServletRequest, HttpServletResponse) 方法
 * 执行该方法获取结果
 * 自动将结果转为 JSON 返回给浏览器
 */
public class BaseServlet extends HttpServlet {
    protected Gson gson = Utils.buildGson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // 基本流程
        // 1.统一设置
        // 设置字符集
        req.setCharacterEncoding("UTF-8");
        resp.setCharacterEncoding("UTF-8");
        // 设置响应内容
        resp.setContentType("application/json;charset=UTF-8");
        // 2.获取地址，解析方法名
        String requestURI = req.getRequestURI();
//        提取最后一个 / 后面的部分作为方法名（如 query）
        String methodName = requestURI.substring(requestURI.lastIndexOf("/") + 1);              // 最后一个斜杠后面的名字
        // 获取方法对象 业务方法必须是public修饰 并且参数必须是HttpServletRequest和HttpServletResponse
        try {
//            使用反射获取与 URI 对应的方法
//            方法必须满足：
//            public 修饰
//            参数为 HttpServletRequest 和 HttpServletResponse
//            调用该方法并获取返回值
            Method method = this.getClass().getMethod(methodName, HttpServletRequest.class, HttpServletResponse.class);
            // 3.通过反射执行方法
            Object ret = method.invoke(this, req, resp);
            // 4.获取方法返回结果 转为json
            gson.toJson(ret, resp.getWriter());
        } catch (NoSuchMethodException | IllegalAccessException e) {
            e.printStackTrace();
            Result result = new Result(0, "业务繁忙，请联系客服！", null);
            gson.toJson(result, resp.getWriter());
            // 向管理员发送邮件或短信，通知异常，记录现场日志
        } catch (InvocationTargetException e) {
            // InvocationTargetException是一个运行时异常， 它的getCause()方法可以获取到异常的原因
            // 使用反射方式执行业务方法，如果业务抛出异常，那么会被包装成InvocationTargetException
            Throwable cause = e.getCause();
            Result result = null;
            if (cause instanceof BizException) {
                result = new Result(0, e.getCause().getMessage(), null);
            } else {
                e.printStackTrace();
                result = new Result(0, "业务繁忙，请联系客服！", null);
            }
            gson.toJson(result, resp.getWriter());
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        this.doGet(req, resp);
    }

}

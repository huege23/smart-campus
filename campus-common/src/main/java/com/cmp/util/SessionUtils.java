package com.cmp.util;

import jakarta.servlet.http.HttpSession;

import java.util.Map;

public class SessionUtils {
    // 获取当前登录管理员的 ID
    public static int getCurrentAdminId(HttpSession session) {
        // 从 session 中获取存储的管理员信息
        Map<String, Object> adminInfo = (Map<String, Object>) session.getAttribute("currentUser");

        // 检查是否存在管理员信息
        if (adminInfo != null) {
            // 提取并返回管理员的 ID，假设 ID 存储为 Integer 类型
            Object id = adminInfo.get("id");
            System.out.println("-------------" + id + "---------------");
            if (id != null) {
                return (int) id;  // 强制转换为 int 类型
            }
        }
        return -1;  // 如果没有找到管理员信息，返回一个默认值（比如 -1）
    }

    // 获取当前登录用户的ID
    public static int getCurrentUserId(HttpSession session) {
        // 从 session 中获取存储的用户信息
        Map<String, Object> userInfo = (Map<String, Object>) session.getAttribute("currentUser");

        // 检查是否存在用户信息
        if (userInfo != null) {
            // 提取并返回用户的 ID，假设 ID 存储为 Integer 类型
            Object id = userInfo.get("id");
            System.out.println("-------------" + id + "---------------");
            if (id != null) {
                return (int) id;  // 强制转换为 int 类型
            }
        }
        return -1;  // 如果没有找到用户信息，返回一个默认值（比如 -1）
    }
}

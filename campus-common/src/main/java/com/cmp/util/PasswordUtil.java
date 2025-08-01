package com.cmp.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {
    // 加密密码
    public static String encryptPassword(String password) {
        // 使用 BCrypt 进行加密
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    // 验证密码
    public static boolean checkPassword(String password, String hashedPassword) {
        // 使用 BCrypt 验证密码是否匹配
        return BCrypt.checkpw(password, hashedPassword);
    }
}

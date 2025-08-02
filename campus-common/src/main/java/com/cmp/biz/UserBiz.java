package com.cmp.biz;

import com.cmp.dao.UserDao;
import com.cmp.util.EmailHelper;
import com.cmp.util.PasswordUtil;
import com.cmp.util.SessionUtils;
import com.cmp.vo.Result;

import java.util.HashMap;
import java.util.Map;

public class UserBiz {
    private UserDao userDao = new UserDao();

    // 修改邮箱
    public Result modifyEmail(Integer userId, String email, String vcode) throws Exception {
        // 验证验证码
        if (!EmailHelper.verifyCode(email, vcode)) {
            return new Result(-2, "验证码错误或已过期", null);
        }

        int result = userDao.updateEmail(userId, email);

        if (result > 0) {
            return new Result(1, "邮箱修改成功", null);
        } else {
            return new Result(0, "邮箱修改失败，请稍后重试", null);
        }
    }

    // 修改密码
    public Result modifyPassword(Integer userId, String newPassword) throws Exception {

        String hashedPassword = PasswordUtil.encryptPassword(newPassword);
        // 更新密码
        int result = userDao.updatePassword(userId, hashedPassword);

        if (result > 0) {
            return new Result(1, "密码修改成功", null);
        } else {
            return new Result(0, "密码修改失败，请稍后重试", null);
        }
    }

    public Result updateAvatar(int userId, String avatar) throws Exception {

        int result = userDao.updateAvatar(userId, avatar);

        if (result > 0) {
            return new Result(1, "头像修改成功", null);
        } else {
            return new Result(0, "头像修改失败，请稍后重试", null);
        }
    }

    // 直接返回 Map 类型的数据
    public Map<String, Object> getUserStatistics() {
        Map<String, Object> result = new HashMap<>();

        try {
            int totalUsers = userDao.countTotalUsers();
            int registeredUsers = userDao.countRegisteredUsers();
            int unactivatedUsers = userDao.countUnactivatedUsers();
            int todayRegisteredUsers = userDao.countTodayRegisteredUsers();

            // 将统计结果放入 Map
            result.put("totalUsers", totalUsers);
            result.put("registeredUsers", registeredUsers);
            result.put("unactivatedUsers", unactivatedUsers);
            result.put("todayRegisteredUsers", todayRegisteredUsers);
        } catch (Exception e) {
            e.printStackTrace();
            result.put("error", "获取用户统计失败");
        }

        return result; // 直接返回 Map
    }

    // 获取用户注册天数
    public int getRegisteredDays(int userId) {
        try {
            // Call the DAO layer to fetch registered days
            return userDao.getRegisteredDays(userId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching registered days", e);
        }

    }
}

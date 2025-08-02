// RepairBiz.java
package com.cmp.biz;

import com.cmp.dao.RepairDao;
import com.cmp.entity.RepairType;
import com.cmp.util.RedisService;
import com.cmp.vo.RepairRequestVO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairBiz {
    private final RepairDao dao = new RepairDao();
    private final RedisService redisService = new RedisService();

    // 查询所有报修类型
    public List<RepairType> listTypes() {
        return dao.queryTypes();
    }

    // 保存报修单及图片列表
    public void save(RepairRequestVO vo) {
        // 必填校验
        if (vo.getCampus() == null
                || vo.getLocationDesc() == null
                || vo.getTypeId() == null
                || vo.getDescription() == null
                || vo.getContactName() == null
                || vo.getContactPhone() == null) {
            throw new BizException("请填写完整报修信息");
        }
        // 图片数量校验
        if (vo.getImageUrls() != null && vo.getImageUrls().size() > 5) {
            throw new BizException("最多只能上传 5 张图片");
        }
        // 插入报修请求
        int reqId = dao.insertRequest(vo);
        // 插入关联图片
        if (vo.getImageUrls() != null) {
            for (String url : vo.getImageUrls()) {
                dao.insertImage(reqId, url);
            }
        }
        // 插入初始进度：状态0 = 待处理
        dao.insertProgress(
                reqId,
                0,
                "您的报修单已成功提交，将快马加鞭为您服务"
        );
    }

    /** 列表 + 分页 */
    public Map<String, Object> listByUser(int userId, int page, int rows) {
        // 计算分页偏移量
        int offset = (page - 1) * rows;

        // 获取报修单的总数
        int total = dao.countByUser(userId);

        // 查询报修单列表
        List<Map<String, Object>> list = dao.queryListByUser(userId, offset, rows);

        // 给每条报修单填充图片列表
        for (Map<String, Object> m : list) {
            int id = (Integer) m.get("id");
            m.put("images", dao.queryImagesByReq(id));  // 获取图片
        }

        // 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("total", total);
        result.put("rows", list);
        return result;
    }


    /** 详情 */
    public Map<String,Object> detail(int reqId) {
        Map<String,Object> m = dao.queryRequestById(reqId);
        m.put("images", dao.queryImagesByReq(reqId));
        m.put("progress", dao.queryProgressByReq(reqId));
        m.put("assignedStaff", dao.queryAssignedStaff(reqId));  // 获取维修人员
        Map<String,Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", m);
        return result;
    }


    public Map<String, Object> listByAdmin(int page, int rows, Integer statusId, Integer typeId, Integer campus, String keyword) {
        int total = dao.countByAdmin(statusId, typeId, campus, keyword);

        int offset = (page - 1) * rows;

        List<Map<String, Object>> list = dao.queryListByAdmin(statusId, typeId, campus, keyword, offset, rows);
        // 给每条报修单填充相关信息，如图片和维修人员等
        for (Map<String, Object> m : list) {
            int id = (Integer) m.get("id");
            m.put("images", dao.queryImagesByReq(id));  // 获取图片
            m.put("assignedStaff", dao.queryAssignedStaff(id));  // 获取维修人员
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("total", total);
        result.put("rows", list);
        return result;
    }

    // 获取可用维修人员
    public List<Map<String, Object>> getAvailableStaff() {
        return dao.queryAvailableStaff();
    }

    // 获取维修人员名称
    public String getStaffName(int staffId) {
        return dao.getStaffName(staffId);
    }

    // 获取维修人员联系电话
    public String getStaffContact(int staffId) {
        return dao.getStaffContact(staffId);
    }


    // 指派维修人员   用户已提交但未派工时
    public void assignStaff(int repairId, int staffId) {
        String staffName = getStaffName(staffId);
        String staffContact = getStaffContact(staffId);

        String message = "您的报修已派工给维修人员：" + staffName + "（电话：" + staffContact + "），正在等待处理，请保持您的电话畅通。";

        dao.assignRepairStaff(repairId, staffId);
        dao.insertProgress(repairId, 1, message);
    }

    // 更新报修单状态，并记录进度
    public void updateStatus(int repairId, int statusId) {
        // 获取维修人员ID (通过 repairId)
        Integer staffId = dao.getStaffIdByRepairId(repairId);
        // 生成状态更新的消息
        String message = generateStatusMessage(repairId, statusId);

        // 如果报修单状态为“已完成”，增加维修人员的维修数
        if (statusId == 3){
            // 已完成
            redisService.updateRepairStaffRanking(staffId, 1);
        }


        dao.updateRepairStatus(repairId, statusId, message);
    }

    // 重新指派维修人员并生成更新进度消息
    public void reassignStaff(int repairId, int staffId) {
        String staffName = getStaffName(staffId);
        String staffContact = getStaffContact(staffId);

//        String message = "您的报修已重新指派给维修人员：" + staffName + "（电话：" + staffContact + "），正在等待处理，请保持您的电话畅通。";
//
//        dao.reassignRepairStaff(repairId, staffId);
//        dao.insertProgress(repairId, 1, message);
        setToPending(repairId);
        assignStaff(repairId, staffId);
    }

    // 设置为待处理
    public void setToPending(int repairId) {
        // 获取维修人员ID (通过 repairId)
        Integer staffId = dao.getStaffIdByRepairId(repairId);
        // 获取当前报修单状态
        Map<String, Object> repairRequest = dao.queryRequestById(repairId);
        int currentStatus = (int) repairRequest.get("statusId");
        // 如果状态是已完成 (statusId = 3)，才执行撤销操作
        if (currentStatus == 3) {
            // 减少维修人员的完成数
            redisService.updateRepairStaffRanking(staffId, -1);
        }
        // 删除非待处理状态的所有进度记录
        dao.deleteProgressForPending(repairId);
        // 更新报修单状态为待处理，并清空维修人员指派信息
        dao.updateRepairStatusToPending(repairId);
    }


    // 根据状态生成消息
    private String generateStatusMessage(int repairId, int statusId) {
        String message = "";
        // 先获取报修单的staffId
        Integer staffId = dao.getStaffIdByRepairId(repairId);

        String staffName = "未指派";
        String staffContact = "";

        if (staffId != null) {
            staffName = getStaffName(staffId);
            staffContact = getStaffContact(staffId);
        }

        switch (statusId) {
            case 1:  // 已派工
                message = "您的报修已派工给维修人员：" + staffName + "（电话：" + staffContact + "），正在等待处理，请保持您的电话畅通。";
                break;
            case 2:  // 处理中
                message = "维修人员：" + "[" + staffName + "]" + " 开始处理您的报修，请保持电话畅通。";
                break;
            case 3:  // 已完成
                message = "维修人员：" + "[" + staffName + "]" + " 已完成您的报修，感谢您的耐心等待。";
                break;
            default:
                message = "状态更新成功";
        }
        return message;
    }

    // 清空 Redis 中的排名数据
    public void clearRankingDataInRedis() {
        redisService.clearRankingDataInRedis();
    }

    // 重新计算并将本周的排名数据写入 Redis
    public void migrateDataToRedis() {
        // 获取本周所有维修人员的完成报修单数量
        List<Map<String, Object>> completedRepairs = dao.getCompletedRepairsThisWeek();

        // 遍历每个维修人员，更新 Redis 中的排名
        for (Map<String, Object> repair : completedRepairs) {
            int staffId = (int) repair.get("staffId");
//            double completedRepairsCount = (double) repair.get("completedRepairs");
            long completedRepairsCountLong = (long) repair.get("completedRepairs");  // 获取 long 类型的值
            double completedRepairsCount = (double) completedRepairsCountLong;  // 转换为 double 类型

            // 将维修人员的完成报修单数存入 Redis
            redisService.updateRepairStaffRanking(staffId, (int) completedRepairsCount);  // 更新 Redis 排名
        }
    }


    public Map<String, Object> getRepairStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("todayRepairs", dao.getTodayRepairs());
        stats.put("totalRepairs", dao.getTotalRepairs());
        stats.put("repairStatusCounts", dao.getRepairStatusCounts());

        // 缓存到 Redis
        redisService.cacheRepairStatistics(stats);

        return stats;
    }






    // 获取今日用户报修数
    public int getRepairOrdersCount(int userId) {
        try {
            return dao.getUserRepairCounts(userId);
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Error fetching registered days", e);
        }

    }

}

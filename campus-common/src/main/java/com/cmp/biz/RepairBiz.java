// RepairBiz.java
package com.cmp.biz;

import com.cmp.dao.RepairDao;
import com.cmp.entity.RepairType;
import com.cmp.vo.RepairRequestVO;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RepairBiz {
    private final RepairDao dao = new RepairDao();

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
    public Map<String,Object> listByUser(int userId, int page, int rows) {
        int total  = dao.countByUser(userId);
        int offset = (page - 1) * rows;
        List<Map<String,Object>> list = dao.queryListByUser(userId, offset, rows);
        // 给每条填充图片列表
        for (Map<String,Object> m : list) {
            int id = (Integer)m.get("id");
            m.put("images", dao.queryImagesByReq(id));
        }
        Map<String,Object> result = new HashMap<>();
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
        Map<String,Object> result = new HashMap<>();
        result.put("code", 1);
        result.put("data", m);
        return result;
    }
}

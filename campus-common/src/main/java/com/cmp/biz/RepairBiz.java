// RepairBiz.java
package com.cmp.biz;

import com.cmp.dao.RepairDao;
import com.cmp.entity.RepairType;
import com.cmp.vo.RepairRequestVO;

import java.util.List;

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
    }
}

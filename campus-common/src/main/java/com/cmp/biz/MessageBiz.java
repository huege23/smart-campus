package com.cmp.biz;

import com.cmp.dao.impl.MessageDaoImpl;
import com.cmp.entity.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageBiz {
    private final MessageDaoImpl dao = new MessageDaoImpl();

    // 发送消息
    public void save(Message baseMsg, List<Integer> receiverIds, int sender_id) {
        if (baseMsg.getType() == 0) {
            // 公告：只保存一条记录，receiverId = null
            baseMsg.setReceiverId(null);
            dao.save(baseMsg);
        } else {
            // 通知：批量插入，每个用户一条
            List<Message> list = new ArrayList<>();
            // 循环选择的用户插入消息数据
            for (Integer rid : receiverIds) {
                Message clone = new Message();
                clone.setTitle(baseMsg.getTitle());
                clone.setContent(baseMsg.getContent());
                clone.setType(1);
                clone.setSenderId(baseMsg.getSenderId());
                clone.setReceiverId(rid);
                list.add(clone);
            }
            dao.saveByGroup(list);
        }
    }

    // 查询消息
    public Object findByPage(String title, Integer type, String startDate, String endDate, int page, int size) {
        return dao.findByPage(title, type, startDate, endDate, page, size);
    }


}


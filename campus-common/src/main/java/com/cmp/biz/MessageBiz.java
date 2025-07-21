package com.cmp.biz;

import com.cmp.dao.impl.MessageDaoImpl;
import com.cmp.entity.Message;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MessageBiz {
    private final MessageDaoImpl dao = new MessageDaoImpl();

    /**
     * ---------------------------------管理员端的消息操作---------------------------------------------------------------
     * @param
     * @return
     */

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



    /**
     * ---------------------------------------------用户端的消息操作-----------------------------------------------------
     * @param userId
     * @return
     */

    // 获取用户未读消息数量
    public int getUnreadCount(int userId) {
        return dao.getUnreadCount(userId);  // 调用 DAO 层获取未读消息数
    }

    // 查询消息
    public Object queryUserMessages(int userId, String title, Integer type, String startDate, String endDate, int page, int size) {
        return dao.findMessagesByUser(userId, title, type, startDate, endDate, page, size);  // 根据用户查询消息
    }

    // 将消息标记为已读
    public boolean markMessageAsRead(int messageId, int userId) {
        return dao.updateMessageReadFlag(messageId, userId);  // 更新消息为已读
    }
}


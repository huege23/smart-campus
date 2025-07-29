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
     *
     * @param
     * @return
     */

    // 获取所有已注册用户的ID
    public List<Integer> getAllRegisteredUserIds() {
        // 调用 DAO 层查询所有注册用户
        return dao.findAllRegisteredUserIds();
    }

    // 发送消息
    public void save(Message baseMsg, List<Integer> receiverIds, int sender_id) {
        if (baseMsg.getType() == 0) {
            // 公告：对所有已注册用户发送
            // 不再将 receiverId 设置为 null，而是将 receiverIds 作为接收者列表
            if (receiverIds.isEmpty()) {
                // 如果公告接收者列表为空（应该为所有已注册用户），
                // 可以调用业务层的 getAllRegisteredUserIds 方法来获取所有已注册的用户 ID
                receiverIds = new MessageBiz().getAllRegisteredUserIds();
            }

            // 批量插入消息数据
            List<Message> list = new ArrayList<>();
            for (Integer rid : receiverIds) {
                Message clone = new Message();
                clone.setTitle(baseMsg.getTitle());
                clone.setContent(baseMsg.getContent());
                clone.setType(0);  // 设置为公告类型
                clone.setSenderId(baseMsg.getSenderId());
                clone.setReceiverId(rid);  // 为每个接收者插入一条记录
                list.add(clone);
            }
            // 批量保存公告消息
            dao.saveByGroup(list);
        } else {
            // 通知：批量插入，每个用户一条
            List<Message> list = new ArrayList<>();
            // 循环选择的用户插入消息数据
            for (Integer rid : receiverIds) {
                Message clone = new Message();
                clone.setTitle(baseMsg.getTitle());
                clone.setContent(baseMsg.getContent());
                clone.setType(1);  // 设置为通知类型
                clone.setSenderId(baseMsg.getSenderId());
                clone.setReceiverId(rid);  // 为每个接收者插入一条记录
                list.add(clone);
            }
            // 批量保存通知消息
            dao.saveByGroup(list);
        }
    }

    // 查询消息
    public Object findByPage(String title, Integer type, String startDate, String endDate, int page, int size) {
        return dao.findByPage(title, type, startDate, endDate, page, size);
    }

    // 批量删除消息
    public void deleteMessages(List<Integer> ids) {
        int result = dao.deleteBatch(ids);
        if (result == 0) {
            throw new BizException("批量删除失败");
        }
    }

    // 撤回单个消息
    public void revokeMessage(int id) {
        int result = dao.revokeById(id);
        if (result == 0) {
            throw new BizException("消息撤回失败");
        }
    }



    /**
     * ---------------------------------------------用户端的消息操作-----------------------------------------------------
     *
     * @param userId
     * @return
     */

    // 获取用户未读消息数量
    public int getUnreadCount(int userId) {
        return dao.getUnreadCount(userId);  // 调用 DAO 层获取未读消息数
    }

    // 查询消息
    public Object queryUserMessages(int userId, Integer type, int page, int size) {
        return dao.findMessagesByUser(userId, type, page, size);  // 根据用户查询消息
    }

    // 将消息标记为已读
    public boolean markMessageAsRead(int messageId, int userId) {
        return dao.updateMessageReadFlag(messageId, userId);  // 更新消息为已读
    }
}


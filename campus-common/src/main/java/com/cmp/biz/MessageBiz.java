//package com.cmp.biz;
//
//import com.cmp.dao.MessageDao;
//import com.cmp.entity.Message;
//
//import java.util.ArrayList;
//import java.util.List;
//
//public class MessageBiz {
//    private final MessageDao dao = new MessageDao();
//
//    // 发送消息
//    public void save(Message baseMsg, List<Integer> receiverIds) {
//        if (baseMsg.getType() == 0) {
//            // 公告：只保存一条记录，receiverId = null
//            baseMsg.setReceiverId(null);
//            dao.insert(baseMsg);
//        } else {
//            // 通知：批量插入，每个用户一条
//            List<Message> list = new ArrayList<>();
//            // 循环选择的用户插入消息数据
//            for (Integer rid : receiverIds) {
//                Message clone = new Message();
//                clone.setTitle(baseMsg.getTitle());
//                clone.setContent(baseMsg.getContent());
//                clone.setType(1);
//                clone.setSenderId(baseMsg.getSenderId());
//                clone.setReceiverId(rid);
//                list.add(clone);
//            }
//            dao.insertBatch(list);
//        }
//    }
//}
//

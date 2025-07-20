package com.cmp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.security.Timestamp;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class Message {
//    private int id;                 // 消息发布id(主键自增）
    private String title;           // 消息标题
    private String content;         // 消息内容
    private int type;               // 消息类型  0公告 1通知
    private int senderId;           // 发布者id
    private Integer receiverId;     // 可为空，公告时为空
//    private Timestamp updatedAt;    // 更新时间

//    public int getId() {
//        return id;
//    }
//
//    public void setId(int id) {
//        this.id = id;
//    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }


//    public Timestamp getUpdatedAt() {
//        return updatedAt;
//    }
//
//    public void setUpdatedAt(Timestamp updatedAt) {
//        this.updatedAt = updatedAt;
//    }
}

package com.cmp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.security.Timestamp;
import java.util.List;
@JsonIgnoreProperties(ignoreUnknown = true)
public class Message {
    private Integer id;                 // 消息发布id(主键自增）
    private String title;           // 消息标题
    private String content;         // 消息内容
    private Integer type;               // 消息类型  0公告 1通知
    private Integer senderId;           // 发布者id
    private Integer receiverId;     // 可为空，公告时为空
    private Boolean readFlag;    // 对应数据库的read_flag

//    private Timestamp updatedAt;    // 更新时间


    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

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

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public void setSenderId(Integer senderId) {
        this.senderId = senderId;
    }

    public Integer getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Integer receiverId) {
        this.receiverId = receiverId;
    }

    public Boolean getReadFlag() {
        return readFlag;
    }

    public void setReadFlag(Boolean readFlag) {
        this.readFlag = readFlag;
    }
}

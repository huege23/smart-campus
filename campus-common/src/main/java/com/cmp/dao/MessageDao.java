package com.cmp.dao;

import com.cmp.entity.Message;
import com.cmp.util.DBHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public interface MessageDao {
    int save(Message msg);

    // 查询所有已注册用户的ID
    List<Integer> findAllRegisteredUserIds();

    void saveByGroup(List<Message> messages);

    Object findByPage(String title, Integer type, String startDate, String endDate, int page, int size);


    int revokeById(int id);
    int deleteBatch(List<Integer> ids);
}


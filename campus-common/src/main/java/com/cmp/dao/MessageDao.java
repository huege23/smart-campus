package com.cmp.dao;

import com.cmp.entity.Message;
import com.cmp.util.DBHelper;

import java.util.ArrayList;
import java.util.List;

public interface MessageDao {
    int save(Message msg);

    void saveByGroup(List<Message> messages);

    List<Message> findByPage(String title, Integer type, String startDate, String endDate, int page, int size);


    int count(String title, Integer type, String startDate, String endDate);
    int revokeById(int id);
    int deleteBatch(List<Integer> ids);
}


package com.cmp.entity;


import com.fasterxml.jackson.annotation.JsonProperty;

import java.sql.Timestamp;

public class RepairStaff {
    private int id;
    private String name;
    private String contact;
    private String status;
    @JsonProperty("createdAt")
    private Timestamp created_at;
    public RepairStaff() {}

    public RepairStaff(int id, String name, String contact, String status) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreated_at() {
        return created_at;
    }

    public void setCreated_at(Timestamp created_at) {
        this.created_at = created_at;
    }

}

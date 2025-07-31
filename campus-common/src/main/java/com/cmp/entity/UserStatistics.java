package com.cmp.entity;

public class UserStatistics {
    private int totalUsers;
    private int registeredUsers;
    private int unactivatedUsers;
    private int todayRegisteredUsers;

    public UserStatistics(int totalUsers, int registeredUsers, int unactivatedUsers, int todayRegisteredUsers) {
        this.totalUsers = totalUsers;
        this.registeredUsers = registeredUsers;
        this.unactivatedUsers = unactivatedUsers;
        this.todayRegisteredUsers = todayRegisteredUsers;
    }

    // Getters and Setters
    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getRegisteredUsers() {
        return registeredUsers;
    }

    public void setRegisteredUsers(int registeredUsers) {
        this.registeredUsers = registeredUsers;
    }

    public int getUnactivatedUsers() {
        return unactivatedUsers;
    }

    public void setUnactivatedUsers(int unactivatedUsers) {
        this.unactivatedUsers = unactivatedUsers;
    }

    public int getTodayRegisteredUsers() {
        return todayRegisteredUsers;
    }

    public void setTodayRegisteredUsers(int todayRegisteredUsers) {
        this.todayRegisteredUsers = todayRegisteredUsers;
    }
}

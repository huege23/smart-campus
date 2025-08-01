package com.cmp.entity;

public class Student {
    private String studentId;  // 学号
    private String name;       // 姓名
    private String className;  // 班级
    private String email;      // 邮箱
    private boolean registered; // 注册状态
    private String registerTime; // 注册时间

    // 无参构造函数
    public Student() {
    }

    // 带参构造函数
    public Student(String studentId, String name, String className) {
        this.studentId = studentId;
        this.name = name;
        this.className = className;
        this.email = ""; // 默认为空
        this.registered = false; // 默认为未注册
        this.registerTime = ""; // 默认为空
    }

    // Getter 和 Setter 方法

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isRegistered() {
        return registered;
    }

    public void setRegistered(boolean registered) {
        this.registered = registered;
    }

    public String getRegisterTime() {
        return registerTime;
    }

    public void setRegisterTime(String registerTime) {
        this.registerTime = registerTime;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", className='" + className + '\'' +
                ", email='" + email + '\'' +
                ", registered=" + registered +
                ", registerTime='" + registerTime + '\'' +
                '}';
    }
}

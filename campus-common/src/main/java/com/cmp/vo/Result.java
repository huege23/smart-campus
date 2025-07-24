package com.cmp.vo;

public class Result {
    int code;
    String msg;
    Object data;
    public Result(int code, String msg, Object data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }
    public Result(int code, Object data) {
        this.code = code;
        this.msg = null;
        this.data = data;
    }
    public Result(int code) {
        this.code = code;
        this.msg = null;
        this.data = null;
    }


    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }
}

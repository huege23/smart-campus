package com.cmp.util;

import com.cmp.biz.BizException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 工具类
 */
public class Utils {
    /**
     * 检查参数是否为空, 包括以下情况:
     * 1.空对象
     * 2.空字符
     * 3.空集合
     */
    public static boolean isEmpty(Object value) {
        if (value == null ||
                value instanceof String && ((String) value).trim().isEmpty() ||
                value instanceof Collection && ((Collection) value).isEmpty() ||
                value instanceof Map && ((Map) value).isEmpty()) {
            return true;
        }
        return false;
    }

    /**
     * 检查参数flag是否为 true, 如果为 true, 抛出BizException异常
     */
    public static void check(boolean flag, String msg) {
        if (flag) {
            throw new BizException(msg);
        }
    }

    /**
     * 检查参数是否为空, 如果为空, 抛出BizException异常
     */
    public static void checkEmpty(Object value, String msg) {
        check(isEmpty(value), msg);
    }

    /**
     * 检查参数是否为空, 如果不为空则返回参数, 否则返回空字符串, 用于动态拼接SQL语句
     * @param value
     * @param condition
     * @param params
     * @return
     */
    public static String appendSqlParameter(Object value,
                                            String condition,
                                            List<Object> params) {
        if(isEmpty(value)) {
            // 返回空字符串
            return "";
        } else {
            // 不为空, 将参数添加到参数列表中
            params.add(value);
            // 返回要拼接SQL语句
            return condition;
        }
    }

    /**
     * 创建SqlBuilder对象, 用于构建SQL语句, 支持链式调用
     */
    public static SqlBuilder buildSql(String sql) {
        return new SqlBuilder(sql);
    }

    /**
     * 构建SQL语句的内部类
     */
    public static class SqlBuilder {
        // 要构建的SQL语句
        private String sql;
        // 要构建的SQL语句的参数列表
        private List<Object> params = new ArrayList<>();
        /**
         * 构造方法
         */
        public SqlBuilder(String sql) {
            this.sql = sql;
        }
        /**
         * 追加参数, 返回当前对象, 方便链式调用
         */
        public SqlBuilder append(Object value,String condition){
            // 如果参数不为空, 则将参数添加到参数列表中, 并将条件拼接到SQL语句中
            if(!isEmpty(value)) {
                // 将参数添加到参数列表中
                params.add(value);
                // 要拼接SQL语句
                sql += condition;
            }
            // 返回当前对象, 方便链式调用
            return this;
        }
        public String getSql() {
            return sql;
        }
        public Object[] getParams() {
            return params.toArray();
        }
    }

    public static Gson buildGson(){
        return new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new TypeAdapter<LocalDateTime>() {
                    @Override
                    public void write(JsonWriter out, LocalDateTime value) throws IOException {
                        out.value(value.toString()); // 序列化为字符串
                    }

                    @Override
                    public LocalDateTime read(JsonReader in) throws IOException {
                        return LocalDateTime.parse(in.nextString()); // 从字符串反序列化
                    }
                })
                .create();
    }
}

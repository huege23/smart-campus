package com.cmp.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class StudentExcel {
    @ExcelProperty("序号")
    private Integer index;  // 序号

    @ExcelProperty("学号")
    private String studentId;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("班级")
    private String className;

    @ExcelProperty("邮箱")
    private String email;

    @ExcelProperty("注册状态")
    private String registeredText; // “已注册” / “未注册”
}

package com.cmp.excel;


import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class StudentExcel {
    @ExcelProperty("序号")
    @ColumnWidth(10)
    private Integer index;  // 序号

    @ExcelProperty("学号")
    @ColumnWidth(20)
    private String studentId;

    @ExcelProperty("姓名")
    @ColumnWidth(18)
    private String name;

    @ExcelProperty("班级")
    @ColumnWidth(25)
    private String className;

    @ExcelProperty("邮箱")
    @ColumnWidth(30)
    private String email;

    @ExcelProperty("注册状态")
    @ColumnWidth(20)
    private String registeredText; // “已注册” / “未注册”
}

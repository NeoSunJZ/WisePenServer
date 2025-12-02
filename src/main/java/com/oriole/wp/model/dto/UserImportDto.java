package com.oriole.wp.model.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class UserImportDto {

    @ExcelProperty(index = 0)
    private int rowIndex;
    @ExcelProperty(index = 1)
    private String username;
    @ExcelProperty(index = 2)
    private String role;
    @ExcelProperty(index = 3)
    private String studentName;
}

package com.oriole.wp.model.entity.user;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String studentName;
    private Long createTime;
    private String role;

    private Integer status;

    public UserInfo() {
    }

    public UserInfo(String username, String password, String studentName, String role, Integer status) {
        this.username = username;
        this.password = password;
        this.studentName = studentName;
        this.role = role;
        this.status = status;
    }

    public void setStudentUserInfo(String username, String password, String studentName) {
        this.username = username;
        this.password = password;
        this.studentName = studentName;

        this.createTime = System.currentTimeMillis();
        this.role = "student";
        this.status = -1;
    }

    public void setUserInfo(String username, String password, String studentName, String role, Integer status) {
        this.username = username;
        this.password = password;
        this.studentName = studentName;
        this.createTime = System.currentTimeMillis();
        this.role = role;
        this.status = status;
    }
}
package com.oriole.wp.model.entity.user;

import lombok.Data;
import org.apache.commons.lang3.RandomStringUtils;

import java.util.List;

@Data
public class ActivityInfo {
    private Integer id;
    private String name;
    private String desc;
    private Long createTime;
    private String createUser;

    public ActivityInfo() {
    }

    public ActivityInfo(String name, String desc, String createUser) {
        this.name = name;
        this.desc = desc;
        this.createUser = createUser;
        this.createTime = System.currentTimeMillis();
    }
}

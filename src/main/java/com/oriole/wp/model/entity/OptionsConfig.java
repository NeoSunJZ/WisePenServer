package com.oriole.wp.model.entity;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;

@Data
public class OptionsConfig{

    private Integer id;
    private String name;
    private String desc;
    private String type;
    private JSONObject options;
    private String createUser;
    private Long createTime;
    private Integer groupId;
}

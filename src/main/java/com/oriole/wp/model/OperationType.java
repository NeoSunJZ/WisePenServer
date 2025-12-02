package com.oriole.wp.model;

public enum OperationType {
    ADD_OR_EDIT("新增或编辑"),
    DELETE("删除"),
    REGISTER("注册"),
    IMPORT("导入"),
    LOGIN("登录");

    private final String name;

    OperationType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

package com.oriole.wp.model;

public enum OperationObjectType {

    ACTIVITY("活动配置"),
    USER("用户配置");

    private final String name;

    OperationObjectType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}

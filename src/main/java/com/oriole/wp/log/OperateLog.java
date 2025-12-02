package com.oriole.wp.log;

import com.oriole.wp.model.OperationObjectType;
import com.oriole.wp.model.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface OperateLog {
    String operateObj();
    OperationObjectType operateObjType();
    OperationType operateType();
}

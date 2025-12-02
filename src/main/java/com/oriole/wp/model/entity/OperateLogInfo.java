package com.oriole.wp.model.entity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
public class OperateLogInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private String username;

    private String operateObj;

    private String operateObjType;

    private Long operateTime;

    private String operateType;

    private String operateDesc;

    private String url;

    private String operateResult;
}

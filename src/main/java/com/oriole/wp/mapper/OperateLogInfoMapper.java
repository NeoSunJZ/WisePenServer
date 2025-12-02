package com.oriole.wp.mapper;

import com.oriole.wp.model.entity.OperateLogInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;


@Mapper
public interface OperateLogInfoMapper {
    void insert(OperateLogInfo operateLogInfo);
    void update(OperateLogInfo operateLogInfo);
    List<OperateLogInfo> selectList(OperateLogInfo operateLogInfo);
}

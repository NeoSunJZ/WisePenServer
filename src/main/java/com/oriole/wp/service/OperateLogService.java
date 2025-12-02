package com.oriole.wp.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.model.entity.OperateLogInfo;
import com.oriole.wp.mapper.OperateLogInfoMapper;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class OperateLogService {

    @Resource
    private OperateLogInfoMapper operateLogInfoMapper;

    public PageInfo<OperateLogInfo> getOperateLogInfoList(OperateLogInfo operateLogInfo, Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum, pageSize, true);
        List<OperateLogInfo> operateLogInfoList = operateLogInfoMapper.selectList(operateLogInfo);
        return new PageInfo<>(operateLogInfoList);
    }
}

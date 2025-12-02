package com.oriole.wp.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.mapper.ActivityInfoMapper;
import com.oriole.wp.model.entity.user.ActivityInfo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class ActivityService {

    @Resource
    private ActivityInfoMapper activityInfoMapper;
    
    public Integer addActivityInfo(String activityName, String activityDescription, String username) {
        ActivityInfo activityInfo = new ActivityInfo(activityName, activityDescription, username);
        activityInfoMapper.insert(activityInfo);
        return activityInfo.getId();
    }

    public ActivityInfo getActivityInfo(Integer activityID) {
        return activityInfoMapper.selectById(activityID);
    }

    public PageInfo<ActivityInfo> getActivityInfoList(Integer pageSize, Integer pageNum) {
        PageHelper.startPage(pageNum, pageSize, true);
        List<ActivityInfo> activityInfoList = activityInfoMapper.selectList();
        return new PageInfo<>(activityInfoList);
    }

    public void updateActivityInfo(ActivityInfo activityInfo) {
        activityInfo.setCreateTime(null);
        activityInfoMapper.update(activityInfo);
    }

    public void deleteActivity(Integer activityID) {
        activityInfoMapper.deleteById(activityID);
    }
}

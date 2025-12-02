package com.oriole.wp.mapper;

import com.oriole.wp.model.entity.user.ActivityInfo;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ActivityInfoMapper {
    ActivityInfo selectById(Integer id);
    void insert(ActivityInfo activityInfo);
    void update(ActivityInfo activityInfo);
    void deleteById(Integer id);

    List<ActivityInfo> selectList();
}

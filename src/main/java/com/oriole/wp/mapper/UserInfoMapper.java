package com.oriole.wp.mapper;

import com.oriole.wp.model.entity.user.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

@Mapper
public interface UserInfoMapper{
    void insert(UserInfo userInfo);
    UserInfo selectByUsername(String username);
    UserInfo selectByUsernameAndPassword(String username, String password);
    void update(UserInfo userInfo);
    List<UserInfo> selectList(Integer activityID);
    void deleteByUsername(String username);
    void updatePasswordAndName(UserInfo userInfo);
}
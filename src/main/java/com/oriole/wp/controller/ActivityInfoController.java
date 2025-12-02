package com.oriole.wp.controller;

import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.auth.AuthUser;
import com.oriole.wp.log.OperateLog;
import com.oriole.wp.model.CommonConstants;
import com.oriole.wp.model.MsgEntity;
import com.oriole.wp.model.OperationObjectType;
import com.oriole.wp.model.OperationType;
import com.oriole.wp.model.entity.user.ActivityInfo;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.service.ActivityService;
import com.oriole.wp.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@Slf4j
public class ActivityInfoController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private UserService userService;

    @GetMapping("/ActivityInfo/getActivityInfoList")
    public MsgEntity<PageInfo<ActivityInfo>> getActivityInfoList(@AuthUser UserInfo userInfo,
                                                           @RequestParam(value = "pageSize") Integer pageSize,
                                                           @RequestParam(value = "pageNum") Integer pageNum) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            PageInfo<ActivityInfo> activityInfoList = activityService.getActivityInfoList(pageSize, pageNum);
            return new MsgEntity<>("SUCCESS", "1", activityInfoList);
        }
        throw new UnauthorizedException();
    }

    @GetMapping("/ActivityInfo/getActivityInfo")
    public MsgEntity<ActivityInfo> getActivityInfoList(@AuthUser UserInfo userInfo, @RequestParam(value = "activityID", required = false) Integer activityID) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            ActivityInfo activityInfo = activityService.getActivityInfo(activityID);
            return new MsgEntity<>("SUCCESS", "1", activityInfo);
        } else {
            throw new UnauthorizedException();
        }
    }

    @OperateLog(operateObj = "新增/编辑活动", operateObjType = OperationObjectType.ACTIVITY, operateType = OperationType.ADD_OR_EDIT)
    @PostMapping("/ActivityInfo/addOrUpdateActivityInfo")
    public MsgEntity<JSONObject> addOrUpdateActivityInfo(@AuthUser UserInfo userInfo,
                                                      @RequestParam(value = "activityID", required = false) Integer activityID,
                                                      @RequestBody ActivityInfo activityInfo) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            if (activityID == null) {
                activityID = activityService.addActivityInfo(activityInfo.getName(), activityInfo.getDesc(), activityInfo.getCreateUser());
            }else {
                activityService.updateActivityInfo(activityInfo);
            }
            JSONObject res = new JSONObject();
            res.put("activityID", activityID);
            return new MsgEntity<>("SUCCESS", "1", res);
        } else {
            throw new UnauthorizedException();
        }
    }

    @OperateLog(operateObj = "删除活动", operateObjType = OperationObjectType.ACTIVITY, operateType = OperationType.DELETE)
    @DeleteMapping("/ActivityInfo/deleteActivity")
    public MsgEntity<String> deleteActivity(@AuthUser UserInfo userInfo, @RequestParam Integer activityID) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            activityService.deleteActivity(activityID);
            return new MsgEntity<>("SUCCESS", "1", null);
        } else {
            throw new UnauthorizedException();
        }
    }
}

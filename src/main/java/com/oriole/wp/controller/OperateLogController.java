package com.oriole.wp.controller;

import com.github.pagehelper.PageInfo;
import com.oriole.wp.auth.AuthUser;
import com.oriole.wp.model.entity.OperateLogInfo;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.model.CommonConstants;
import com.oriole.wp.model.MsgEntity;
import com.oriole.wp.service.OperateLogService;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class OperateLogController {

    @Autowired
    private OperateLogService operateLogService;

    @GetMapping("/OperateLogInfo/getOperateLogInfoList")
    public MsgEntity<PageInfo<OperateLogInfo>> getOperateLogInfoList(@AuthUser UserInfo userInfo,
                                                                     @RequestBody OperateLogInfo operateLogInfo,
                                                                     @RequestParam(value = "pageSize") Integer pageSize,
                                                                     @RequestParam(value = "pageNum") Integer pageNum) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            PageInfo<OperateLogInfo> operateLogInfoList = operateLogService.getOperateLogInfoList(operateLogInfo, pageSize, pageNum);
            return new MsgEntity<>("SUCCESS", "1", operateLogInfoList);
        } else {
            throw new UnauthorizedException();
        }
    }
}

package com.oriole.wp.controller;

import com.alibaba.excel.EasyExcel;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.auth.AuthUser;
import com.oriole.wp.model.dto.user.UserRegisterDto;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.log.OperateLog;
import com.oriole.wp.model.*;
import com.oriole.wp.model.dto.user.ChangePasswordDto;
import com.oriole.wp.model.dto.UserImportDto;
import com.oriole.wp.service.UserExcelListener;
import com.oriole.wp.service.UserService;
import com.oriole.wp.util.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.UnauthorizedException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@Slf4j
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    JwtUtils jwtUtils;

    public String buildToken(String username, String role) {
        Map<String, Object> chaim = new HashMap<>();
        chaim.put("username", username);
        chaim.put("role", role);
        return jwtUtils.encode(username, 24 * 60 * 60 * 1000, chaim);
    }

    @OperateLog(operateObj = "预注册", operateObjType = OperationObjectType.USER, operateType = OperationType.REGISTER)
    @PostMapping("/userInfo/preRegister")
    public MsgEntity<String> preRegister(@RequestBody UserRegisterDto userRegisterDto) {
        userService.preRegister(
                userRegisterDto.getUsername(), userRegisterDto.getPassword(), userRegisterDto.getStudentName());
        return new MsgEntity<>("SUCCESS", "1", null);
    }

    @OperateLog(operateObj = "用户登录", operateObjType = OperationObjectType.USER, operateType = OperationType.LOGIN)
    @PostMapping("/userInfo/login")
    public MsgEntity<String> login(@RequestParam String username, @RequestParam String password) {
        UserInfo userInfo = userService.login(username, password);
        return new MsgEntity<>("SUCCESS", "1", buildToken(userInfo.getUsername(), userInfo.getRole()));
    }

    @GetMapping("/userInfo/getUserInfo")
    public MsgEntity<UserInfo> getUserInfo(@AuthUser UserInfo userInfo) {
        UserInfo userInfoFull = userService.selectByUsername(userInfo.getUsername());
        userInfoFull.setPassword(null);
        return new MsgEntity<>("SUCCESS", "1", userInfoFull);
    }

    @PostMapping("/userInfo/logout")
    public MsgEntity<String> logout(@AuthUser UserInfo userInfo) {
        userService.logout(userInfo.getUsername());
        return new MsgEntity<>("SUCCESS", "1", null);
    }

    @PostMapping("/userInfo/sendForgetPasswordMail")
    public MsgEntity<String> sendForgetPasswordMail(@RequestBody UserInfo userInfo) {
        userService.sendForgetPasswordMail(userInfo.getUsername(), userInfo.getStudentName());
        return new MsgEntity<>("SUCCESS", "1", null);
    }

    @PostMapping("/userInfo/changePasswordByToken")
    public MsgEntity<String> changePasswordByToken(@RequestBody ChangePasswordDto changePasswordDto) {
        userService.changePasswordByToken(changePasswordDto.getToken(), changePasswordDto.getNewPassword());
        return new MsgEntity<>("SUCCESS", "1", null);
    }


    @OperateLog(operateObj = "修改密码", operateObjType = OperationObjectType.USER, operateType = OperationType.ADD_OR_EDIT)
    @PostMapping("/userInfo/changePasswordByUser")
    public MsgEntity<String> changePasswordByUser(@AuthUser UserInfo userInfo, @RequestBody ChangePasswordDto changePasswordDto) {
        userService.changePasswordByUser(userInfo.getUsername(), changePasswordDto.getOldPassword(), changePasswordDto.getNewPassword());
        return new MsgEntity<>("SUCCESS", "1", null);
    }

    @OperateLog(operateObj = "导入用户[教师]", operateObjType = OperationObjectType.USER, operateType = OperationType.IMPORT)
    @PostMapping("/userInfo/teacher/importUsers")
    public MsgEntity<String> importUsers(@AuthUser UserInfo userInfo,
                                         @RequestParam(value = "file") MultipartFile file) throws IOException {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            UserExcelListener userExcelListener = new UserExcelListener();
            EasyExcel.read(file.getInputStream(), UserImportDto.class, userExcelListener).sheet().doRead();
            List<UserImportDto> results = userExcelListener.entity;
            userService.importUsers(results);
            return new MsgEntity<>("SUCCESS", "1", null);
        }
        throw new UnauthorizedException();
    }

    @OperateLog(operateObj = "删除用户[教师]", operateObjType = OperationObjectType.USER, operateType = OperationType.DELETE)
    @PostMapping("/userInfo/teacher/delUser")
    public MsgEntity<String> delUser(@AuthUser UserInfo userInfo,
                                     @RequestParam String username) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            userService.delUser(username);
            return new MsgEntity<>("SUCCESS", "1", null);
        }
        throw new UnauthorizedException();
    }

    @OperateLog(operateObj = "编辑用户[教师]", operateObjType = OperationObjectType.USER, operateType = OperationType.ADD_OR_EDIT)
    @PostMapping("/userInfo/teacher/addOrUpdateUserInfo")
    public MsgEntity<String> addOrUpdateUserInfoByTeacher(@AuthUser UserInfo userInfo,
                                                          @RequestParam(value = "username", required = false) String username,
                                                          @RequestBody UserInfo newUserInfo) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            if (username == null) {
                userService.newUserInfo(newUserInfo.getUsername(), newUserInfo.getPassword(), newUserInfo.getStudentName(),
                        newUserInfo.getRole(), newUserInfo.getStatus());
            }else {
                userService.updateUserInfo(newUserInfo);
                System.out.println(newUserInfo.getRole());
            }
            return new MsgEntity<>("SUCCESS", "1", "");
        } else {
            throw new UnauthorizedException();
        }
    }

    @GetMapping("/userInfo/teacher/getUserInfoList")
    public MsgEntity<PageInfo<UserInfo>> getUserInfoList(@AuthUser UserInfo userInfo,
                                                         @RequestParam(value = "pageSize") Integer pageSize,
                                                         @RequestParam(value = "pageNum") Integer pageNum,
                                                         @RequestParam(required = false) Integer activityID) {
        if (CommonConstants.USER_ROLE_TEACHER.equals(userInfo.getRole())) {
            PageInfo<UserInfo> userInfoList = userService.getUserInfoList(pageSize, pageNum, activityID);
            return new MsgEntity<>("SUCCESS", "1", userInfoList);
        }
        throw new UnauthorizedException();
    }
}

package com.oriole.wp.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.mapper.UserInfoMapper;
import com.oriole.wp.model.BusinessException;
import com.oriole.wp.model.CommonConstants;
import com.oriole.wp.model.dto.UserImportDto;
import com.oriole.wp.util.JavaMailUtils;
import com.oriole.wp.util.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Service
@Slf4j
public class UserService {
    @Resource
    UserInfoMapper userInfoMapper;

    @Autowired
    JavaMailUtils javaMailUtils;

    @Autowired
    JwtUtils jwtUtils;

    @Value("${user.default-password}")
    private String defaultPassword;

    @Value("${user.forget-mail.title}")
    private String forgetMailTitle;

    @Value("${user.forget-mail.contentTemplate}")
    private String forgetMailContentTemplate;

    @Value("${user.forget-mail.mail-suffix}")
    private String forgetMailSuffix;


    public UserInfo login(String username, String password) {
        UserInfo userInfo = userInfoMapper.selectByUsernameAndPassword(username, password);
        if (userInfo == null) {
            throw new BusinessException("-2", "用户名或密码错误");
        } else if (userInfo.getStatus().equals(-1)) {
            throw new BusinessException("-3","用户尚未通过审核");
        }else if (userInfo.getStatus().equals(-2)) {
            throw new BusinessException("-4","用户已经被封禁或删除");
        }
        return userInfo;
    }

    public void logout(String username) {
        //TODO:注销掉Token
    }

    public UserInfo selectByUsername(String username) {
        return userInfoMapper.selectByUsername(username);
    }

    public PageInfo<UserInfo> getUserInfoList(Integer pageSize, Integer pageNum, Integer activityID) {
        PageHelper.startPage(pageNum, pageSize, true);
        List<UserInfo> userInfoList = userInfoMapper.selectList(activityID);
        return new PageInfo<>(userInfoList);
    }

    public void preRegister(String username, String password, String studentName) {
        checkUsername(username);
        addUser(username, password, studentName);
    }

    public void addUser(String username, String password, String studentName) {
        UserInfo userInfo = new UserInfo();
        userInfo.setStudentUserInfo(username, password, studentName);
        if (password == null) {
            userInfo.setPassword(defaultPassword);
        }
        userInfoMapper.insert(userInfo);
    }

    public void newUserInfo(String username, String password, String studentName, String role, Integer status) {
        UserInfo userInfo = new UserInfo();
        userInfo.setUserInfo(username, password, studentName, role, status);
        if (password == null) {
            userInfo.setPassword(defaultPassword);
        }
        userInfoMapper.insert(userInfo);
    }

    public void checkUsername(String username) {
        UserInfo registerUser = userInfoMapper.selectByUsername(username);
        if (registerUser != null){
            if (registerUser.getStatus().equals(0)){
                throw new BusinessException("-3", "账号已存在！");
            }else {
                throw new BusinessException("-2", "账号已存在且状态异常！");
            }
        }
    }

    public void sendForgetPasswordMail(String username, String studentName) {
        UserInfo userInfo = userInfoMapper.selectByUsername(username);
        if (userInfo != null){
            if (userInfo.getStudentName().equals(studentName)){
                if (userInfo.getStatus().equals(0)){
                    // 构建一次性token
                    Map<String, Object> chaim = new HashMap<>();
                    chaim.put("username", username);
                    String token = jwtUtils.encode(username, 10 * 60 * 1000, chaim); // 十分钟有效期
                    // 构建Content
                    String content = forgetMailContentTemplate.replace("{token}", token);
                    String toMail = username + forgetMailSuffix;
                    javaMailUtils.postMessage(forgetMailTitle, content, toMail);
                }else {
                    throw new BusinessException("-4", "账号状态异常，不能找回密码！");
                }
            } else {
                throw new BusinessException("-3", "账号真实姓名不匹配！");
            }
        } else {
            throw new BusinessException("-2", "账号不存在！");
        }
    }

    public void changePasswordByToken(String token, String newPassword) {
        if(jwtUtils.isVerify(token)){
            String username = (String) jwtUtils.decode(token).get("username");
            UserInfo userInfo = userInfoMapper.selectByUsername(username);
            userInfo.setPassword(newPassword);
            userInfoMapper.update(userInfo);
        }else {
            throw new BusinessException("-2", "Token无效！");
        }
    }

    public void changePasswordByUser(String username, String oldPassword, String newPassword) {
            UserInfo userInfo = userInfoMapper.selectByUsername(username);
        if(userInfo.getUsername().equals(oldPassword)){
            userInfo.setPassword(newPassword);
            userInfoMapper.update(userInfo);
        }else {
            throw new BusinessException("-2", "用户旧密码输入错误！");
        }
    }

    public void delUser(String username) {
        userInfoMapper.deleteByUsername(username);
    }

    public void importUsers(List<UserImportDto> results) {
        Long createTime = System.currentTimeMillis();
        for (UserImportDto result : results) {
            UserInfo userInfo = new UserInfo();
            userInfo.setUsername(result.getUsername());
            userInfo.setPassword(defaultPassword);
            userInfo.setStudentName(result.getStudentName());
            userInfo.setCreateTime(createTime);
            if ("教师".equals(result.getRole())) {
                userInfo.setRole(CommonConstants.USER_ROLE_TEACHER);
            }else {
                userInfo.setRole(CommonConstants.USER_ROLE_STUDENT);
            }
            userInfoMapper.insert(userInfo);
        }
    }

    public void updateUserInfo(UserInfo updateUserInfo) {
        updateUserInfo.setCreateTime(null); // 不能修改用户创建时间
        userInfoMapper.update(updateUserInfo);
    }
}

package com.oriole.wp.interceptor;

import com.oriole.wp.model.entity.OperateLogInfo;
import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.log.OperateLog;
import com.oriole.wp.mapper.OperateLogInfoMapper;
import com.oriole.wp.model.MsgEntity;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.CodeSignature;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.text.SimpleDateFormat;

@Aspect
@Component
@Slf4j
public class OperateLogAspect {

    @Resource
    OperateLogInfoMapper operateLogInfoMapper;

    //线程变量
    private static final ThreadLocal<OperateLogInfo> threadLocal = new ThreadLocal<>();

    @Around("@annotation(com.oriole.wp.log.OperateLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = null;
        if (requestAttributes != null) {
            request = (HttpServletRequest) requestAttributes.resolveReference(RequestAttributes.REFERENCE_REQUEST);
        }
        String url = "";
        if (request != null) {
            url = request.getRequestURL().toString();
        }
        String operateObjType = "";
        String operateObj = "";
        String operateType = "";
        String username = "";
        String isSuccess = "ERROR";
        long current = System.currentTimeMillis();
        //获取注解中的配置信息
        OperateLog operateLog = getMethodAnnotation(joinPoint, OperateLog.class);
        if (operateLog != null) {
            operateObj = operateLog.operateObj();
            operateType = operateLog.operateType().getName();
            operateObjType = operateLog.operateObjType().getName();
        }
        //获取参数中的用户信息
        Object[] args = joinPoint.getArgs();
        String[] names = ((CodeSignature) joinPoint.getSignature()).getParameterNames();
        StringBuilder desc = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            String parameterName = names[i];
            //用户登录，去除密码
            if ("username".equals(parameterName)){
                username = args[i].toString();
            }
            if ("password".equals(parameterName) || "file".equals(parameterName)){
                continue;
            }
            if ("userInfo".equals(parameterName) && args[i] != null) {
                username = ((UserInfo)args[i]).getUsername();
            }else {
                desc.append(parameterName).append("=").append(args[i]).append(";");
            }
        }
        OperateLogInfo operateLogInfo = new OperateLogInfo();
        operateLogInfo.setOperateTime(current);
        operateLogInfo.setOperateObj(operateObj);
        operateLogInfo.setOperateType(operateType);
        operateLogInfo.setOperateResult(isSuccess);
        operateLogInfo.setOperateObjType(operateObjType);
        operateLogInfo.setUrl(url);
        operateLogInfo.setUsername(username);
        operateLogInfo.setOperateDesc(desc.toString());
        threadLocal.remove();
        threadLocal.set(operateLogInfo);
        operateLogInfoMapper.insert(operateLogInfo);
        Object result = null;
        // 执行目标方法
        try{
            result = joinPoint.proceed(args);
        }catch (Exception e){
            operateLogInfo.setOperateDesc(operateLogInfo.getOperateDesc() + "result:" + e.getMessage());
            operateLogInfoMapper.update(operateLogInfo);
            throw e;
        }
        return result;
    }

    @AfterReturning(pointcut = "@annotation(com.oriole.wp.log.OperateLog)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Object result) {
        if (result instanceof MsgEntity) {
            OperateLogInfo operateLogInfo = threadLocal.get();
            MsgEntity response = (MsgEntity) result;
            String code = response.getCode();
            if ("1".equals(code)) {
                operateLogInfo.setOperateResult("SUCCESS");
            }
            if (!operateLogInfo.getUrl().contains("/userInfo/login")){
                //用户登录不记录token，其余记录返回
                operateLogInfo.setOperateDesc(operateLogInfo.getOperateDesc() + "result:" + response.getMsg());
            }
            //数据库更新操作日志
            operateLogInfoMapper.update(operateLogInfo);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            log.info(String.format("%s用户在%s,操作%s,进行%s,操作结果:%b",
                    operateLogInfo.getUsername(),
                    sdf.format(operateLogInfo.getOperateTime()),
                    operateLogInfo.getOperateType(),
                    operateLogInfo.getOperateObj(),
                    "SUCCESS"));
        }
    }

    private <T extends Annotation> T getMethodAnnotation(ProceedingJoinPoint joinPoint, Class<T> annotationClass) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        Method method = methodSignature.getMethod();
        if (method != null && method.isAnnotationPresent(annotationClass)) {
            return method.getAnnotation(annotationClass);
        }
        return null;
    }
}

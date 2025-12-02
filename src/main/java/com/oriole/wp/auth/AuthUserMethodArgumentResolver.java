package com.oriole.wp.auth;

import com.oriole.wp.model.entity.user.UserInfo;
import com.oriole.wp.util.JwtUtils;
import io.jsonwebtoken.Claims;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.MethodParameter;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;

@Component
public class AuthUserMethodArgumentResolver implements HandlerMethodArgumentResolver {

    @Autowired
    JwtUtils jwtUtils;

    @Override
    public boolean supportsParameter(MethodParameter parameter) {
        if (parameter.hasParameterAnnotation(AuthUser.class)) {
            return true;
        }
        return false;
    }

    @Override
    public Object resolveArgument(MethodParameter parameter, ModelAndViewContainer mavContainer, NativeWebRequest webRequest, WebDataBinderFactory binderFactory) {
        if (parameter.hasParameterAnnotation(AuthUser.class)) {
            Claims claims = jwtUtils.decode((String) SecurityUtils.getSubject().getPrincipal());
            UserInfo userInfo = new UserInfo();

            userInfo.setUsername((String)claims.get("username"));
            userInfo.setRole((String) claims.get("role"));
            return userInfo;
        }
        return null;
    }
}

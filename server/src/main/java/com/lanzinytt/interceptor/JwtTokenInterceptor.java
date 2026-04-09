package com.lanzinytt.interceptor;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.constant.JwtClaimsConstant;
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.properties.JwtProperties;
import com.lanzinytt.util.JwtUtil;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor{


    @Autowired
    private JwtProperties jwtProperties;

    @Value("${bookstore.jwt.sign-check-enabled}")
    private boolean SignCheckEnabled;

    /**
     * 拦截器做token校验
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        if(!(handler instanceof HandlerMethod)){
            return true; //当前拦截的不是动态方法直接放行
        }
        //1、从请求头中获取令牌
        String token =request.getHeader(jwtProperties.getSignTokenName());
        //2、校验令牌
        try{
            log.info("jwt校验:{}",token);
            Claims claims=JwtUtil.parseJWT(jwtProperties.getSignSecretKey(), token);
            Long Id=Long.valueOf(claims.get(JwtClaimsConstant.ID).toString());
            log.info("当前账号id:{}",Id);
            BaseContext.setCurrentId(Id);
            
            // 解析角色
            Integer role = 0; // 默认普通用户
            if (claims.get(JwtClaimsConstant.ROLE) != null) {
                role = Integer.parseInt(claims.get(JwtClaimsConstant.ROLE).toString());
            }
            BaseContext.setCurrentRole(role);
            log.info("当前角色:{}", role);
            
            // 检查方法/类上的 @AdminOnly 权限
            HandlerMethod hm = (HandlerMethod) handler;
            AdminOnly adminAnn = hm.getMethodAnnotation(AdminOnly.class);
            if (adminAnn == null) {
                adminAnn = hm.getBeanType().getAnnotation(AdminOnly.class);
            }
            if (adminAnn != null && role < adminAnn.value()) {
                log.warn("权限不足: 需要 {}, 实际 {}", adminAnn.value(), role);
                response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403
                return false;
            }
            
            return true;
        }catch(Exception e){
            if(!SignCheckEnabled&&token==null){
                log.info("开发环境跳过令牌校验");
                BaseContext.setCurrentId(143322L);
                BaseContext.setCurrentRole(2); // 超级管理员
                return true;
            }
            response.setStatus(401);
            return false;
        }
    }

    /**
     * 显式删除threadlocal中缓存
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
            @Nullable Exception ex) throws Exception {
                BaseContext.removeCurrentId();
                BaseContext.removeCurrentRole();
        }
}


package com.lanzinytt.interceptor;

import org.springframework.lang.Nullable;
import org.springframework.lang.NonNull;
import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.lanzinytt.annotation.AdminOnly;
import com.lanzinytt.context.BaseContext;
import com.lanzinytt.util.GatewayUserUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor{

    @Value("${bookstore.jwt.sign-check-enabled:false}")
    private boolean SignCheckEnabled;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler)
            throws Exception {
        if(!(handler instanceof HandlerMethod)){
            return true;
        }

        try{
            // 从网关传递的请求头中获取用户信息
            Long Id = GatewayUserUtil.getUserId();
            Integer role = GatewayUserUtil.getUserRole();

            if(Id != null){
                log.info("从网关获取用户信息, 用户ID:{}, 角色:{}", Id, role);
                BaseContext.setCurrentId(Id);
                BaseContext.setCurrentRole(role != null ? role : 0);

                // 检查 @AdminOnly 权限
                HandlerMethod hm = (HandlerMethod) handler;
                AdminOnly adminAnn = hm.getMethodAnnotation(AdminOnly.class);
                if (adminAnn == null) {
                    adminAnn = hm.getBeanType().getAnnotation(AdminOnly.class);
                }
                if (adminAnn != null && role != null && role < adminAnn.value()) {
                    log.warn("权限不足: 需要 {}, 实际 {}", adminAnn.value(), role);
                    response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                    return false;
                }

                return true;
            } else {
                // 开发环境下跳过检查
                if(!SignCheckEnabled){
                    log.info("开发环境跳过令牌校验");
                    BaseContext.setCurrentId(143322L);
                    BaseContext.setCurrentRole(2);
                    return true;
                }
                log.warn("缺少用户信息");
                response.setStatus(HttpStatus.SC_UNAUTHORIZED);
                return false;
            }
        }catch(Exception e){
            log.error("拦截器异常: {}", e.getMessage());
            if(!SignCheckEnabled){
                log.info("开发环境跳过令牌校验");
                BaseContext.setCurrentId(143322L);
                BaseContext.setCurrentRole(2);
                return true;
            }
            response.setStatus(HttpStatus.SC_UNAUTHORIZED);
            return false;
        }
    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler,
            @Nullable Exception ex) throws Exception {
        BaseContext.removeCurrentId();
        BaseContext.removeCurrentRole();
    }
}

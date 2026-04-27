package com.lanzinytt.interceptor;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import com.lanzinytt.context.BaseContext;
import com.lanzinytt.util.GatewayUserUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class JwtTokenInterceptor implements HandlerInterceptor {

    @Value("${bookstore.jwt.sign-check-enabled:false}")
    private boolean signCheckEnabled;

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        try {
            Long id = GatewayUserUtil.getUserId();
            Integer role = GatewayUserUtil.getUserRole();

            if (id != null) {
                log.info("从网关获取用户信息, 用户ID:{}, 角色:{}", id, role);
                BaseContext.setCurrentId(id);
                BaseContext.setCurrentRole(role != null ? role : 0);
                return true;
            }

            if (!signCheckEnabled) {
                log.info("开发环境跳过令牌校验");
                BaseContext.setCurrentId(143322L);
                BaseContext.setCurrentRole(2);
                return true;
            }

            log.warn("缺少用户信息");
            response.setStatus(HttpStatus.SC_UNAUTHORIZED);
            return false;
        } catch (Exception e) {
            log.error("拦截器异常: {}", e.getMessage());
            if (!signCheckEnabled) {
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
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull Object handler, @Nullable Exception ex) throws Exception {
        BaseContext.removeCurrentId();
        BaseContext.removeCurrentRole();
    }
}

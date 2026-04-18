package com.lanzinytt.util;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 从 Gateway 传递的请求头中提取用户信息
 */
public class GatewayUserUtil {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final String USER_ROLE_HEADER = "X-User-Role";

    /**
     * 获取当前用户ID
     */
    public static Long getUserId() {
        String userId = getHeader(USER_ID_HEADER);
        if (userId == null || userId.isEmpty()) {
            return null;
        }
        return Long.parseLong(userId);
    }

    /**
     * 获取当前用户角色
     */
    public static Integer getUserRole() {
        String role = getHeader(USER_ROLE_HEADER);
        if (role == null || role.isEmpty()) {
            return null;
        }
        return Integer.parseInt(role);
    }

    /**
     * 从请求头获取值
     */
    private static String getHeader(String headerName) {
        ServletRequestAttributes attributes = 
            (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            return null;
        }
        HttpServletRequest request = attributes.getRequest();
        return request.getHeader(headerName);
    }
}

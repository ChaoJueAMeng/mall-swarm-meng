package com.macro.mall.portal.config;

import com.macro.mall.common.constant.AuthConstant;
import com.macro.mall.common.context.UserContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Component
    public static class UserHeaderInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
            String userId = request.getHeader(AuthConstant.USER_ID_HEADER);
            String username = request.getHeader(AuthConstant.USER_HEADER);
            String clientType = request.getHeader(AuthConstant.CLIENT_TYPE_HEADER);
            if (StringUtils.hasText(userId)) {
                UserContext.setUserId(Long.valueOf(userId));
            }
            if (StringUtils.hasText(username)) {
                UserContext.setUsername(username);
            }
            if (StringUtils.hasText(clientType)) {
                UserContext.setClientType(clientType);
            }
            return true;
        }

        @Override
        public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                    Object handler, Exception ex) {
            UserContext.clear();
        }
    }

    private final UserHeaderInterceptor userHeaderInterceptor;

    public WebMvcConfig(UserHeaderInterceptor userHeaderInterceptor) {
        this.userHeaderInterceptor = userHeaderInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userHeaderInterceptor).addPathPatterns("/**");
    }
}

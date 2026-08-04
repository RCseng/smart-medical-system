package com.huiyi.common.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 只拦截业务 API 路径，前端路由和静态资源不受影响
        registry.addInterceptor(new SaInterceptor(handle -> StpUtil.checkLogin()))
                .addPathPatterns(
                        "/account/**",
                        "/doctor/**",
                        "/drugCompany/**",
                        "/material/**",
                        "/city/**",
                        "/sale/**",
                        "/drug/**",
                        "/home/**"
                )
                .excludePathPatterns(
                        "/account/login",
                        "/captcha",
                        "/file/upload",
                        "/upload/**",
                        "/doc.html",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/webjars/**",
                        "/swagger-resources/**"
                );
    }
}

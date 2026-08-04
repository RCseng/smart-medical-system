package com.huiyi.common.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

/**
 * SPA fallback: Vue Router history 模式支持
 * 非 API 非静态资源的路径返回 index.html
 */
@Configuration
public class SpaWebMvcConfig implements WebMvcConfigurer {

    private static final String[] STATIC_PATHS = {"/index.html", "/favicon.ico", "/assets/**"};

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 上传文件映射
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:D:/zhyl/back/uploads/");

        // 标准静态资源映射
        registry.addResourceHandler("/index.html", "/favicon.ico", "/assets/**")
                .addResourceLocations("classpath:/static/index.html",
                        "classpath:/static/favicon.ico",
                        "classpath:/static/assets/");

        // SPA fallback: 所有非 API 请求找不到资源时返回 index.html
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        Resource resource = location.createRelative(resourcePath);
                        if (resource.exists() && resource.isReadable()) {
                            return resource;
                        }
                        // fallback to index.html for SPA routes
                        Resource index = location.createRelative("index.html");
                        if (index.exists() && index.isReadable()) {
                            return index;
                        }
                        return null;
                    }
                });
    }
}

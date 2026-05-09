package com.mooc.config;

import com.mooc.interceptor.JwtInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 配置拦截器等Web相关组件
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源映射，将/images/路径映射到实际的images目录
        String imagesPath = System.getProperty("user.dir") + "/images/";
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + imagesPath);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        JwtInterceptor jwtInterceptor = new JwtInterceptor();
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**") // 拦截所有API请求
                .excludePathPatterns(
                        "/api/user/login",           // 排除登录接口
                        "/api/user/register",        // 排除注册接口
                        "/api/user/check-account",   // 排除账号检查接口
                        "/api/user/check-email",     // 排除邮箱检查接口
                        "/api/Claw/**",              // 排除Claw智能体开放接口
                        "/api/images/get/*",        // 排除图片获取接口（更精确的路径）
                        "/api/proxy/**",             // 排除代理接口
                        "/api/course/list",          // 排除课程列表接口（游客可访问）
                        "/api/course/list-with-details", // 排除课程详情列表接口（游客可访问）
                        "/api/course/*",             // 排除单个课程详情接口（游客可访问）
                        "/api/category/**",          // 排除分类接口（游客可访问）
                        "/api/school/**",            // 排除学校接口（游客可访问）
                        "/api/teacher/**",           // 排除教师接口（游客可访问）
                        "/api/comment/**",           // 排除评论接口（游客可访问）
                        "/api/school-rank/**",       // 排除学校排名接口（游客可访问）
                        "/api/satisfaction/**",      // 排除满意度接口（游客可访问）
                        "/api/subject-rank/**",      // 排除优势学科接口（游客可访问）
                        "/api/major-rank/**"         // 排除专业排名接口（游客可访问）
                );
    }
}

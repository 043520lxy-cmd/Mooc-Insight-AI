package com.mooc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Comment配置类 - 包含处理Comment相关的配置
 */
@Configuration
public class CommentConfig {

    /**
     * 打印配置信息
     */
    @Bean
    public void commentConfigInfo() {
        System.out.println("===========================================================");
        System.out.println("评论数据按课程ID分表存储在MySQL数据库中");
        System.out.println("表命名规则: comment_course_{course_id}");
        System.out.println("===========================================================");
    }
}
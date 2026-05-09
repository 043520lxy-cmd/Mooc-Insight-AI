package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论实体类 - 使用数据库存储
 */
@Data
public class Comment {

    private Integer commentId;
    private Integer courseId;
    private Long commenterId;
    private String userNickName;
    private String context;
    private Integer mark;
    private Integer agreeCount;
    private LocalDateTime commentTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 课程关联（用于查询结果映射）
    private Course course;
}
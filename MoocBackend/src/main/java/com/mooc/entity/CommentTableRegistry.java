package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论分表注册表实体类
 * 用于记录已创建的评论分表信息
 */
@Data
public class CommentTableRegistry {

    private Integer id;
    private Integer courseId;
    private String tableName;
    private Integer commentCount = 0;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
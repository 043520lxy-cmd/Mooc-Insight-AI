package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Course {

    private Integer courseId;
    private Integer categoryId;
    private Integer schoolId;
    private Integer teacherId;
    private String courseName;
    private Integer enrollmentCount;
    private String imageUrl;
    private String courseUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    
    // 关联实体（用于查询结果映射）
    private Category category;
    private School school;
    private Teacher teacher;
}
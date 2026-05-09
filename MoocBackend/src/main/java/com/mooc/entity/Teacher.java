package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Teacher {

    private Integer teacherId;
    private String teacherName;
    private String teacherUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
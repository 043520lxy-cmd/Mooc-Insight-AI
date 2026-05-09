package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class School {

    private Integer schoolId;
    private String schoolName;
    private String schoolSn;
    private String schoolUrl;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
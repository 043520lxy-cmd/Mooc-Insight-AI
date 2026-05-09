package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Category {

    private Integer id;
    private String category;
    private String description;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学校历年排名实体类
 * 对应数据库表：school_ranks
 */
@Data
public class RkSchoolRank {
    
    /**
     * 主键ID
     */
    private Integer id;
    
    /**
     * 学校ID，关联school_basic表
     */
    private Integer schoolId;
    
    /**
     * 年份
     */
    private Integer year;
    
    /**
     * 排名
     */
    private String ranking;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
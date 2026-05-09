package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 优势学科实体类
 * 对应数据库表：subject_ranks
 */
@Data
public class RkSubjectRank {
    
    /**
     * 主键ID
     */
    private Integer id;
    
    /**
     * 学校ID，关联school_basic表
     */
    private Integer schoolId;
    
    /**
     * 学科名称
     */
    private String subjectName;
    
    /**
     * 学科等级
     */
    private String subjectLevel;
    
    /**
     * 学科排名
     */
    private Integer subjectRank;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
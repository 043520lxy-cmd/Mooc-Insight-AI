package com.mooc.entity;

import lombok.Data;

/**
 * 学生满意度实体类
 * 对应数据库表：satisfaction_items
 */
@Data
public class RkSatisfactionItem {
    
    /**
     * 主键ID
     */
    private Integer id;
    
    /**
     * 学校ID，关联school_basic表
     */
    private Integer schoolId;
    
    /**
     * 满意度项目名称
     */
    private String itemName;
    
    /**
     * 满意度评分（百分比字符串）
     */
    private String satisfactionRate;
    
    /**
     * 排名区间
     */
    private String rankRange;
    
    /**
     * 项目排序
     */
    private Integer itemOrder;
    
    // 注意：数据库表中没有create_time和update_time字段
}
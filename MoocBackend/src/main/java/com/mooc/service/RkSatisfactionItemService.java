package com.mooc.service;

import com.mooc.entity.RkSatisfactionItem;

import java.util.List;

/**
 * 学生满意度服务接口
 */
public interface RkSatisfactionItemService {
    
    /**
     * 根据学校ID获取满意度项目
     *
     * @param schoolId 学校ID
     * @return 满意度项目列表
     */
    List<RkSatisfactionItem> getSatisfactionItemsBySchoolId(Integer schoolId);
    
    /**
     * 根据学校ID和项目名称获取满意度
     *
     * @param schoolId 学校ID
     * @param itemName 项目名称
     * @return 满意度信息
     */
    RkSatisfactionItem getSatisfactionItemBySchoolIdAndItemName(Integer schoolId, String itemName);
    
    /**
     * 根据项目名称获取所有学校的满意度
     *
     * @param itemName 项目名称
     * @return 满意度列表
     */
    List<RkSatisfactionItem> getSatisfactionItemsByItemName(String itemName);
    
    /**
     * 获取所有满意度数据
     *
     * @return 所有满意度数据
     */
    List<RkSatisfactionItem> getAllSatisfactionItems();
    
    /**
     * 根据学校ID获取平均满意度
     *
     * @param schoolId 学校ID
     * @return 平均满意度
     */
    Double getAverageSatisfactionBySchoolId(Integer schoolId);
    
    /**
     * 获取所有满意度项目名称
     *
     * @return 项目名称列表
     */
    List<String> getAllItemNames();
}
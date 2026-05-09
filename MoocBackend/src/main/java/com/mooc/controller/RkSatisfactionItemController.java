package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkSatisfactionItem;
import com.mooc.service.RkSatisfactionItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学生满意度控制器
 * 提供学生满意度相关的API接口
 */
@RestController
@RequestMapping("/api/satisfaction")
public class RkSatisfactionItemController {
    
    @Autowired
    private RkSatisfactionItemService rkSatisfactionItemService;
    
    /**
     * 根据学校ID获取满意度项目
     *
     * @param schoolId 学校ID
     * @return 满意度项目列表
     */
    @GetMapping("/school/{schoolId}")
    public Result<List<RkSatisfactionItem>> getSatisfactionItemsBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            List<RkSatisfactionItem> satisfactionItems = rkSatisfactionItemService.getSatisfactionItemsBySchoolId(schoolId);
            return Result.success(satisfactionItems);
        } catch (Exception e) {
            return Result.error("获取学校满意度项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID和项目名称获取满意度
     *
     * @param schoolId 学校ID
     * @param itemName 项目名称
     * @return 满意度信息
     */
    @GetMapping("/school/{schoolId}/item/{itemName}")
    public Result<RkSatisfactionItem> getSatisfactionItemBySchoolIdAndItemName(
            @PathVariable Integer schoolId, 
            @PathVariable String itemName) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        if (!StringUtils.hasText(itemName)) {
            return Result.error("项目名称不能为空");
        }
        
        try {
            RkSatisfactionItem satisfactionItem = rkSatisfactionItemService.getSatisfactionItemBySchoolIdAndItemName(schoolId, itemName);
            if (satisfactionItem != null) {
                return Result.success(satisfactionItem);
            } else {
                return Result.error("未找到指定学校的该满意度项目");
            }
        } catch (Exception e) {
            return Result.error("获取满意度项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据项目名称获取所有学校的满意度
     *
     * @param itemName 项目名称
     * @return 满意度列表
     */
    @GetMapping("/item/{itemName}")
    public Result<List<RkSatisfactionItem>> getSatisfactionItemsByItemName(@PathVariable String itemName) {
        if (!StringUtils.hasText(itemName)) {
            return Result.error("项目名称不能为空");
        }
        
        try {
            List<RkSatisfactionItem> satisfactionItems = rkSatisfactionItemService.getSatisfactionItemsByItemName(itemName);
            return Result.success(satisfactionItems);
        } catch (Exception e) {
            return Result.error("获取满意度项目失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有满意度数据
     *
     * @return 所有满意度数据
     */
    @GetMapping("/all")
    public Result<List<RkSatisfactionItem>> getAllSatisfactionItems() {
        try {
            List<RkSatisfactionItem> satisfactionItems = rkSatisfactionItemService.getAllSatisfactionItems();
            return Result.success(satisfactionItems);
        } catch (Exception e) {
            return Result.error("获取所有满意度数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID获取平均满意度
     *
     * @param schoolId 学校ID
     * @return 平均满意度
     */
    @GetMapping("/school/{schoolId}/average")
    public Result<Double> getAverageSatisfactionBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            Double averageSatisfaction = rkSatisfactionItemService.getAverageSatisfactionBySchoolId(schoolId);
            return Result.success(averageSatisfaction);
        } catch (Exception e) {
            return Result.error("获取学校平均满意度失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有满意度项目名称
     *
     * @return 项目名称列表
     */
    @GetMapping("/item-names")
    public Result<List<String>> getAllItemNames() {
        try {
            List<String> itemNames = rkSatisfactionItemService.getAllItemNames();
            return Result.success(itemNames);
        } catch (Exception e) {
            return Result.error("获取满意度项目名称失败: " + e.getMessage());
        }
    }
}
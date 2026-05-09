package com.mooc.mapper;

import com.mooc.entity.RkSatisfactionItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学生满意度数据访问层
 */
@Mapper
public interface RkSatisfactionItemMapper {
    
    /**
     * 根据学校ID查询满意度项目
     *
     * @param schoolId 学校ID
     * @return 满意度项目列表
     */
    List<RkSatisfactionItem> findBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 根据学校ID和项目名称查询满意度
     *
     * @param schoolId 学校ID
     * @param itemName 项目名称
     * @return 满意度信息
     */
    RkSatisfactionItem findBySchoolIdAndItemName(@Param("schoolId") Integer schoolId, @Param("itemName") String itemName);
    
    /**
     * 根据项目名称查询所有学校的满意度
     *
     * @param itemName 项目名称
     * @return 满意度列表
     */
    List<RkSatisfactionItem> findByItemName(@Param("itemName") String itemName);
    
    /**
     * 查询所有满意度数据
     *
     * @return 所有满意度数据
     */
    List<RkSatisfactionItem> findAll();
    
    /**
     * 根据学校ID查询平均满意度
     * 注意：satisfaction_rate是字符串类型，需要转换为数值后计算平均值
     *
     * @param schoolId 学校ID
     * @return 平均满意度
     */
    Double findAverageSatisfactionBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 获取所有满意度项目名称
     *
     * @return 项目名称列表
     */
    List<String> findAllItemNames();
}
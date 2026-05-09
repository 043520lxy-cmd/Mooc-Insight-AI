package com.mooc.service;

import com.mooc.entity.RkSchool;

import java.util.List;

/**
 * 学校排名服务接口
 */
public interface RkSchoolService {
    
    /**
     * 获取所有学校列表（按排名排序）
     *
     * @return 学校列表
     */
    List<RkSchool> getAllSchools();
    
    /**
     * 根据学校ID获取学校详情
     *
     * @param id 学校ID
     * @return 学校详情
     */
    RkSchool getSchoolById(Integer id);
    
    /**
     * 根据学校中文名获取学校信息
     *
     * @param schoolCn 学校中文名
     * @return 学校信息
     */
    RkSchool getSchoolByName(String schoolCn);
    
    /**
     * 根据学校类型获取学校列表
     *
     * @param schoolType 学校类型
     * @return 学校列表
     */
    List<RkSchool> getSchoolsByType(String schoolType);
    
    /**
     * 根据学校所在城市获取学校列表
     *
     * @param schoolCity 学校所在城市
     * @return 学校列表
     */
    List<RkSchool> getSchoolsByCity(String schoolCity);
    
    /**
     * 根据关键词搜索学校
     *
     * @param keyword 关键词
     * @return 学校列表
     */
    List<RkSchool> searchSchools(String keyword);
    
    /**
     * 分页获取学校列表
     *
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 学校列表
     */
    List<RkSchool> getSchoolsWithPagination(int page, int size);
    
    /**
     * 根据条件分页查询学校
     *
     * @param schoolType 学校类型
     * @param schoolCity 学校所在城市
     * @param keyword 关键词
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 学校列表
     */
    List<RkSchool> getSchoolsByCondition(String schoolType, String schoolCity, String keyword, int page, int size);
    
    /**
     * 获取学校总数
     *
     * @return 学校总数
     */
    Long getTotalSchoolCount();
    
    /**
     * 根据条件获取学校数量
     *
     * @param schoolType 学校类型
     * @param schoolCity 学校所在城市
     * @param keyword 关键词
     * @return 学校数量
     */
    Long getSchoolCountByCondition(String schoolType, String schoolCity, String keyword);
    

    
    /**
     * 获取所有学校类型
     *
     * @return 学校类型列表
     */
    List<String> getAllSchoolTypes();
    
    /**
     * 获取所有学校城市
     *
     * @return 学校城市列表
     */
    List<String> getAllSchoolCities();
}
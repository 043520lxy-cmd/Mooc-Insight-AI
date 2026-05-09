package com.mooc.service;

import com.mooc.entity.RkMajorRank;

import java.util.List;
import java.util.Map;

/**
 * 专业排名服务接口
 */
public interface RkMajorRankService {
    
    /**
     * 获取所有专业排名（按排名排序）
     *
     * @return 专业排名列表
     */
    List<RkMajorRank> getAllMajorRanks();
    
    /**
     * 根据学校ID获取专业排名
     *
     * @param schoolId 学校ID
     * @return 专业排名列表
     */
    List<RkMajorRank> getMajorRanksBySchoolId(Integer schoolId);
    
    /**
     * 根据学校ID获取排名前N的专业
     *
     * @param schoolId 学校ID
     * @param limit 限制数量
     * @return 专业排名列表
     */
    List<RkMajorRank> getTopMajorRanksBySchoolId(Integer schoolId, int limit);
    
    /**
     * 统计学校A+专业数量
     *
     * @param schoolId 学校ID
     * @return A+专业数量
     */
    Long countAPlusMajorsBySchoolId(Integer schoolId);
    
    /**
     * 获取学校专业等级统计
     *
     * @param schoolId 学校ID
     * @return 专业等级统计列表
     */
    List<Map<String, Object>> getMajorLevelStatsBySchoolId(Integer schoolId);
    
    /**
     * 分页获取学校专业排名
     *
     * @param schoolId 学校ID
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 分页结果
     */
    Map<String, Object> getMajorRanksWithPagination(Integer schoolId, Integer page, Integer size);
}
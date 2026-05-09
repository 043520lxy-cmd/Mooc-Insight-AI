package com.mooc.service;

import com.mooc.entity.RkSchoolRank;

import java.util.List;

/**
 * 学校历年排名服务接口
 */
public interface RkSchoolRankService {
    
    /**
     * 根据学校ID获取历年排名
     *
     * @param schoolId 学校ID
     * @return 历年排名列表
     */
    List<RkSchoolRank> getSchoolRanksBySchoolId(Integer schoolId);
    
    /**
     * 根据学校ID和年份获取排名
     *
     * @param schoolId 学校ID
     * @param year 年份
     * @return 排名信息
     */
    RkSchoolRank getSchoolRankBySchoolIdAndYear(Integer schoolId, Integer year);
    
    /**
     * 根据年份获取所有学校排名
     *
     * @param year 年份
     * @return 排名列表
     */
    List<RkSchoolRank> getSchoolRanksByYear(Integer year);
    
    /**
     * 获取所有排名数据
     *
     * @return 所有排名数据
     */
    List<RkSchoolRank> getAllSchoolRanks();
    
    /**
     * 根据学校ID获取最新排名
     *
     * @param schoolId 学校ID
     * @return 最新排名
     */
    RkSchoolRank getLatestSchoolRankBySchoolId(Integer schoolId);
}
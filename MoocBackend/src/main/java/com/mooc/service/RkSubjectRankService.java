package com.mooc.service;

import com.mooc.entity.RkSubjectRank;

import java.util.List;

/**
 * 优势学科服务接口
 */
public interface RkSubjectRankService {
    
    /**
     * 根据学校ID获取优势学科
     *
     * @param schoolId 学校ID
     * @return 优势学科列表
     */
    List<RkSubjectRank> getSubjectRanksBySchoolId(Integer schoolId);
    
    /**
     * 根据学校ID和学科名称获取学科排名
     *
     * @param schoolId 学校ID
     * @param subjectName 学科名称
     * @return 学科排名信息
     */
    RkSubjectRank getSubjectRankBySchoolIdAndSubjectName(Integer schoolId, String subjectName);
    
    /**
     * 根据学科名称获取所有学校的学科排名
     *
     * @param subjectName 学科名称
     * @return 学科排名列表
     */
    List<RkSubjectRank> getSubjectRanksBySubjectName(String subjectName);
    
    /**
     * 根据学科等级获取学科排名
     *
     * @param subjectLevel 学科等级
     * @return 学科排名列表
     */
    List<RkSubjectRank> getSubjectRanksBySubjectLevel(String subjectLevel);
    
    /**
     * 获取所有学科排名数据
     *
     * @return 所有学科排名数据
     */
    List<RkSubjectRank> getAllSubjectRanks();
    
    /**
     * 根据学校ID获取A+等级学科数量
     *
     * @param schoolId 学校ID
     * @return A+等级学科数量
     */
    Integer getAPlusSubjectCountBySchoolId(Integer schoolId);
    
    /**
     * 获取所有学科名称
     *
     * @return 学科名称列表
     */
    List<String> getAllSubjectNames();
    
    /**
     * 获取所有学科等级
     *
     * @return 学科等级列表
     */
    List<String> getAllSubjectLevels();
}
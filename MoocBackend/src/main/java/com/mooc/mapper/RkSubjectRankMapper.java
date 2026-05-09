package com.mooc.mapper;

import com.mooc.entity.RkSubjectRank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学科排名数据访问层
 */
@Mapper
public interface RkSubjectRankMapper {
    
    /**
     * 查询所有学科排名（按排名排序）
     *
     * @return 学科排名列表
     */
    List<RkSubjectRank> findAll();
    
    /**
     * 根据学校ID查询学科排名
     *
     * @param schoolId 学校ID
     * @return 学科排名列表
     */
    List<RkSubjectRank> findBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 根据学校ID和学科名称查询学科排名
     *
     * @param schoolId 学校ID
     * @param subjectName 学科名称
     * @return 学科排名信息
     */
    RkSubjectRank findBySchoolIdAndSubjectName(@Param("schoolId") Integer schoolId, @Param("subjectName") String subjectName);
    
    /**
     * 根据学科名称查询所有学校的学科排名
     *
     * @param subjectName 学科名称
     * @return 学科排名列表
     */
    List<RkSubjectRank> findBySubjectName(@Param("subjectName") String subjectName);
    
    /**
     * 根据学科等级查询学科排名
     *
     * @param subjectLevel 学科等级
     * @return 学科排名列表
     */
    List<RkSubjectRank> findBySubjectLevel(@Param("subjectLevel") String subjectLevel);
    
    /**
     * 根据学校ID查询A+等级学科数量
     *
     * @param schoolId 学校ID
     * @return A+等级学科数量
     */
    Integer countAPlusSubjectsBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 获取所有学科名称
     *
     * @return 学科名称列表
     */
    List<String> findAllSubjectNames();
    
    /**
     * 获取所有学科等级
     *
     * @return 学科等级列表
     */
    List<String> findAllSubjectLevels();
    

}
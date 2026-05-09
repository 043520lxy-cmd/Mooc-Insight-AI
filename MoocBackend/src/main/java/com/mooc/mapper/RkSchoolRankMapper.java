package com.mooc.mapper;

import com.mooc.entity.RkSchoolRank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学校排名数据访问层
 */
@Mapper
public interface RkSchoolRankMapper {
    
    /**
     * 查询所有学校排名（按排名排序）
     *
     * @return 学校排名列表
     */
    List<RkSchoolRank> findAll();
    
    /**
     * 根据学校ID查询学校历年排名
     *
     * @param schoolId 学校ID
     * @return 学校排名列表
     */
    List<RkSchoolRank> findBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 根据学校ID和年份查询学校排名
     *
     * @param schoolId 学校ID
     * @param year 年份
     * @return 学校排名信息
     */
    RkSchoolRank findBySchoolIdAndYear(@Param("schoolId") Integer schoolId, @Param("year") Integer year);
    
    /**
     * 根据年份查询所有学校排名
     *
     * @param year 年份
     * @return 学校排名列表
     */
    List<RkSchoolRank> findByYear(@Param("year") Integer year);
    
    /**
     * 根据学校ID查询最新排名
     *
     * @param schoolId 学校ID
     * @return 学校排名信息
     */
    RkSchoolRank findLatestBySchoolId(@Param("schoolId") Integer schoolId);
    

}
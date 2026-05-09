package com.mooc.mapper;

import com.mooc.entity.RkMajorRank;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 专业排名数据访问层
 */
@Mapper
public interface RkMajorRankMapper {
    
    /**
     * 查询所有专业排名（按排名排序）
     *
     * @return 专业排名列表
     */
    List<RkMajorRank> findAll();
    

    
    /**
     * 根据学校ID查询专业排名
     *
     * @param schoolId 学校ID
     * @return 专业排名列表
     */
    List<RkMajorRank> findBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 根据学校ID查询排名前N的专业
     *
     * @param schoolId 学校ID
     * @param limit 限制数量
     * @return 专业排名列表
     */
    List<RkMajorRank> findTopMajorsBySchoolId(@Param("schoolId") Integer schoolId, @Param("limit") int limit);
    
    /**
     * 统计学校A+专业数量
     *
     * @param schoolId 学校ID
     * @return A+专业数量
     */
    Long countAPlusMajorsBySchoolId(@Param("schoolId") Integer schoolId);
    
    /**
     * 获取学校专业等级统计
     *
     * @param schoolId 学校ID
     * @return 专业等级统计列表
     */
    List<java.util.Map<String, Object>> getMajorLevelStatsBySchoolId(@Param("schoolId") Integer schoolId);
    

}
package com.mooc.mapper;

import com.mooc.entity.RkSchool;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 学校排名数据访问层
 */
@Mapper
public interface RkSchoolMapper {
    
    /**
     * 查询所有学校（按ID排序，代表排名）
     *
     * @return 学校列表
     */
    List<RkSchool> findAll();
    
    /**
     * 根据ID查询学校
     *
     * @param id 学校ID
     * @return 学校信息
     */
    RkSchool findById(@Param("id") Integer id);
    
    /**
     * 根据学校中文名查询
     *
     * @param schoolCn 学校中文名
     * @return 学校信息
     */
    RkSchool findBySchoolCn(@Param("schoolCn") String schoolCn);
    
    /**
     * 根据学校类型查询
     *
     * @param schoolType 学校类型
     * @return 学校列表
     */
    List<RkSchool> findBySchoolType(@Param("schoolType") String schoolType);
    
    /**
     * 根据学校所在城市查询
     *
     * @param schoolCity 学校所在城市
     * @return 学校列表
     */
    List<RkSchool> findBySchoolCity(@Param("schoolCity") String schoolCity);
    
    /**
     * 根据关键词搜索学校
     *
     * @param keyword 关键词
     * @return 学校列表
     */
    List<RkSchool> findByKeyword(@Param("keyword") String keyword);
    
    /**
     * 分页查询学校
     *
     * @param offset 偏移量
     * @param size 每页大小
     * @return 学校列表
     */
    List<RkSchool> findWithPagination(@Param("offset") int offset, @Param("size") int size);
    
    /**
     * 获取学校总数
     *
     * @return 学校总数
     */
    Long countAll();
    
    /**
     * 根据条件获取学校数量
     *
     * @param schoolType 学校类型
     * @param schoolCity 学校所在城市
     * @param keyword 关键词
     * @return 学校数量
     */
    Long countByCondition(@Param("schoolType") String schoolType, 
                          @Param("schoolCity") String schoolCity, 
                          @Param("keyword") String keyword);
    
    /**
     * 根据条件分页查询学校
     *
     * @param schoolType 学校类型
     * @param schoolCity 学校所在城市
     * @param keyword 关键词
     * @param offset 偏移量
     * @param size 每页大小
     * @return 学校列表
     */
    List<RkSchool> findByCondition(@Param("schoolType") String schoolType, 
                                   @Param("schoolCity") String schoolCity, 
                                   @Param("keyword") String keyword,
                                   @Param("offset") int offset, 
                                   @Param("size") int size);
}
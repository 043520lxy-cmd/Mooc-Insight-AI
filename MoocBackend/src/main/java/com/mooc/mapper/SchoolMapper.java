package com.mooc.mapper;

import com.mooc.entity.School;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SchoolMapper {
    
    List<School> findAll();
    
    School findById(@Param("schoolId") Integer schoolId);
    
    int insert(School school);
    
    int update(School school);
    
    int deleteById(@Param("schoolId") Integer schoolId);
}
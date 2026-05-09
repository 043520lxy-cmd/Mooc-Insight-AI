package com.mooc.mapper;

import com.mooc.entity.Teacher;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface TeacherMapper {
    
    List<Teacher> findAll();
    
    Teacher findById(@Param("teacherId") Integer teacherId);
    
    Teacher findByTeacherName(@Param("teacherName") String teacherName);
    
    Teacher findFirstByTeacherName(@Param("teacherName") String teacherName);
    
    int insert(Teacher teacher);
    
    int update(Teacher teacher);
    
    int deleteById(@Param("teacherId") Integer teacherId);
}
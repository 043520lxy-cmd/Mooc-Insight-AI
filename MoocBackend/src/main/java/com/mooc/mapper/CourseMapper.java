package com.mooc.mapper;

import com.mooc.entity.Course;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CourseMapper {
    
    List<Course> findAll();
    
    List<Course> findAllWithDetails();
    
    Course findById(@Param("id") Integer id);
    
    Course findByIdWithDetails(@Param("id") Integer id);
    
    List<Course> findByCategoryId(@Param("categoryId") Integer categoryId);
    
    List<Course> findByCategoryIdWithDetails(@Param("categoryId") Integer categoryId);
    
    List<Course> findBySchoolId(@Param("schoolId") Integer schoolId);
    
    List<Course> findBySchoolIdWithDetails(@Param("schoolId") Integer schoolId);
    
    List<Course> findBySchoolName(@Param("schoolName") String schoolName);
    
    List<Course> findBySchoolNameWithDetails(@Param("schoolName") String schoolName);
    
    List<Course> findByTeacherId(@Param("teacherId") Integer teacherId);
    
    List<Course> findByTeacherIdWithDetails(@Param("teacherId") Integer teacherId);
    
    List<Course> findByCourseNameContaining(@Param("keyword") String keyword);
    
    List<Course> findByCourseNameContainingWithDetails(@Param("keyword") String keyword);
    
    int insert(Course course);
    
    int update(Course course);
    
    int deleteById(@Param("id") Integer id);
}
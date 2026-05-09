package com.mooc.service;

import com.mooc.entity.Course;

import java.util.List;

public interface CourseService {
    
    List<Course> getAllCourses();
    
    List<Course> getAllCoursesWithDetails();
    
    Course getCourseById(Integer id);
    
    Course getCourseByIdWithDetails(Integer id);
    
    List<Course> getCoursesByCategoryId(Integer categoryId);
    
    List<Course> getCoursesByCategoryIdWithDetails(Integer categoryId);
    
    List<Course> getCoursesBySchoolId(Integer schoolId);
    
    List<Course> getCoursesBySchoolIdWithDetails(Integer schoolId);
    
    List<Course> getCoursesBySchoolName(String schoolName);
    
    List<Course> getCoursesBySchoolNameWithDetails(String schoolName);
    
    List<Course> getCoursesByTeacherId(Integer teacherId);
    
    List<Course> getCoursesByTeacherIdWithDetails(Integer teacherId);
    
    List<Course> searchCoursesByName(String keyword);
    
    List<Course> searchCoursesByNameWithDetails(String keyword);
    
    Course saveCourse(Course course);
    
    String syncCourses();
}
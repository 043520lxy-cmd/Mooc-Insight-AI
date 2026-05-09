package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.Course;
import com.mooc.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Autowired
    private CourseService courseService;
    
    @GetMapping("/list")
    public Result<List<Course>> getAllCourses() {
        return Result.success(courseService.getAllCoursesWithDetails());
    }
    
    @GetMapping("/list-with-details")
    public Result<List<Course>> getAllCoursesWithDetails() {
        return Result.success(courseService.getAllCoursesWithDetails());
    }
    
    @GetMapping("/{id}")
    public Result<Course> getCourseById(@PathVariable Integer id) {
        Course course = courseService.getCourseByIdWithDetails(id);
        if (course != null) {
            return Result.success(course);
        } else {
            return Result.error("课程不存在");
        }
    }
    
    @GetMapping("/category/{categoryId}")
    public Result<List<Course>> getCoursesByCategoryId(@PathVariable Integer categoryId) {
        return Result.success(courseService.getCoursesByCategoryIdWithDetails(categoryId));
    }
    
    @GetMapping("/school/{schoolId}")
    public Result<List<Course>> getCoursesBySchoolId(@PathVariable Integer schoolId) {
        return Result.success(courseService.getCoursesBySchoolIdWithDetails(schoolId));
    }
    
    @GetMapping("/teacher/{teacherId}")
    public Result<List<Course>> getCoursesByTeacherId(@PathVariable Integer teacherId) {
        return Result.success(courseService.getCoursesByTeacherIdWithDetails(teacherId));
    }
    
    @GetMapping("/search")
    public Result<List<Course>> searchCoursesByName(@RequestParam String keyword) {
        return Result.success(courseService.searchCoursesByNameWithDetails(keyword));
    }
    
    @PostMapping("/sync")
    public Result<String> syncCourses() {
        return Result.success(courseService.syncCourses());
    }
}
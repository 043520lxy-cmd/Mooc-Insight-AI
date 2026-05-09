package com.mooc.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.mooc.entity.Course;
import com.mooc.entity.Teacher;
import com.mooc.mapper.CourseMapper;
import com.mooc.mapper.CategoryMapper;
import com.mooc.mapper.TeacherMapper;
import com.mooc.mapper.SchoolMapper;
import com.mooc.service.CourseService;
import com.mooc.service.ImageService;
import com.mooc.utils.PythonRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class CourseServiceImpl implements CourseService {

    @Autowired
    private CourseMapper courseMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private SchoolMapper schoolMapper;
    
    @Autowired
    private PythonRunner pythonRunner;
    
    @Autowired
    private ImageService imageService;
    
    @Override
    public List<Course> getAllCourses() {
        return courseMapper.findAll();
    }
    
    @Override
    public List<Course> getAllCoursesWithDetails() {
        return courseMapper.findAllWithDetails();
    }
    
    @Override
    public Course getCourseById(Integer id) {
        return courseMapper.findById(id);
    }
    
    @Override
    public Course getCourseByIdWithDetails(Integer id) {
        return courseMapper.findByIdWithDetails(id);
    }
    
    @Override
    public List<Course> getCoursesByCategoryId(Integer categoryId) {
        return courseMapper.findByCategoryId(categoryId);
    }
    
    @Override
    public List<Course> getCoursesByCategoryIdWithDetails(Integer categoryId) {
        return courseMapper.findByCategoryIdWithDetails(categoryId);
    }
    
    @Override
    public List<Course> getCoursesBySchoolId(Integer schoolId) {
        return courseMapper.findBySchoolId(schoolId);
    }
    
    @Override
    public List<Course> getCoursesBySchoolIdWithDetails(Integer schoolId) {
        return courseMapper.findBySchoolIdWithDetails(schoolId);
    }
    
    @Override
    public List<Course> getCoursesBySchoolName(String schoolName) {
        return courseMapper.findBySchoolName(schoolName);
    }
    
    @Override
    public List<Course> getCoursesBySchoolNameWithDetails(String schoolName) {
        return courseMapper.findBySchoolNameWithDetails(schoolName);
    }
    
    @Override
    public List<Course> getCoursesByTeacherId(Integer teacherId) {
        return courseMapper.findByTeacherId(teacherId);
    }
    
    @Override
    public List<Course> getCoursesByTeacherIdWithDetails(Integer teacherId) {
        return courseMapper.findByTeacherIdWithDetails(teacherId);
    }
    
    @Override
    public List<Course> searchCoursesByName(String keyword) {
        return courseMapper.findByCourseNameContaining(keyword);
    }
    
    @Override
    public List<Course> searchCoursesByNameWithDetails(String keyword) {
        return courseMapper.findByCourseNameContainingWithDetails(keyword);
    }
    
    @Override
    public Course saveCourse(Course course) {
        if (course.getCourseId() == null) {
            courseMapper.insert(course);
        } else {
            courseMapper.update(course);
        }
        return course;
    }
    
    @Override
    public String syncCourses() {
        try {
            // 获取项目根目录
            String projectRoot = System.getProperty("user.dir");
            String pythonScript = projectRoot + "/python/get_courses_mysql.py";
            
            System.out.println("=== 开始启动Python脚本同步课程数据 ===");
            System.out.println("项目根目录: " + projectRoot);
            System.out.println("Python脚本路径: " + pythonScript);
            
            // 检查文件是否存在
            java.io.File scriptFile = new java.io.File(pythonScript);
            if (!scriptFile.exists()) {
                String errorMsg = "Python脚本文件不存在: " + pythonScript;
                System.err.println(errorMsg);
                return errorMsg;
            }
            
            // 构建Python命令
            // ProcessBuilder processBuilder = new ProcessBuilder("python", "-u", pythonScript);
            ProcessBuilder processBuilder = new ProcessBuilder("/opt/mooc/python-env/bin/python", "-u", pythonScript);
            processBuilder.directory(new java.io.File(projectRoot + "/python"));
            processBuilder.redirectErrorStream(true);
            
            // 设置环境变量解决中文乱码问题
            processBuilder.environment().put("PYTHONIOENCODING", "utf-8");
            
            System.out.println("正在启动Python进程...");
            
            // 启动Python脚本
            Process process = processBuilder.start();
            
            System.out.println("Python进程已启动，PID: " + process.pid());
            
            // 同步执行，等待脚本完成
            try {
                // 读取进程输出，使用UTF-8编码解决中文乱码
                java.io.BufferedReader reader = new java.io.BufferedReader(
                    new java.io.InputStreamReader(process.getInputStream(), "UTF-8"));
                
                String line;
                while ((line = reader.readLine()) != null) {
                    System.out.println("[Python输出] " + line);
                }
                
                int exitCode = process.waitFor();
                System.out.println("=== Python脚本执行完成，退出码: " + exitCode + " ===");
                
                if (exitCode == 0) {
                    return "课程数据同步成功完成！";
                } else {
                    String errorMsg = "Python脚本执行失败，退出码: " + exitCode;
                    System.err.println(errorMsg);
                    return errorMsg;
                }
            } catch (Exception e) {
                String errorMsg = "Python脚本执行异常: " + e.getMessage();
                System.err.println(errorMsg);
                e.printStackTrace();
                return errorMsg;
            }
            
        } catch (Exception e) {
            String errorMsg = "启动Python脚本失败: " + e.getMessage();
            System.err.println(errorMsg);
            e.printStackTrace();
            return errorMsg;
        }
    }

}
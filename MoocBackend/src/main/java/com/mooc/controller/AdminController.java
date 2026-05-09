package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.User;
import com.mooc.entity.Course;
import com.mooc.entity.School;
import com.mooc.entity.Teacher;
import com.mooc.service.UserService;
import com.mooc.service.CourseService;
import com.mooc.service.CommentService;
import com.mooc.mapper.SchoolMapper;
import com.mooc.mapper.TeacherMapper;
import com.mooc.repository.DynamicCommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * 管理员控制器
 * 提供管理员专用功能
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CommentService commentService;
    
    @Autowired
    private SchoolMapper schoolMapper;
    
    @Autowired
    private TeacherMapper teacherMapper;
    
    @Autowired
    private DynamicCommentRepository dynamicCommentRepository;

    /**
     * 获取系统统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getSystemStats(HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 获取用户统计
            List<User> allUsers = userService.getAllUsers();
            long totalUsers = allUsers.stream().filter(user -> user.getUserRole() == 1).count(); // 只统计普通用户
            long activeUsers = allUsers.stream().filter(user -> user.getUserStatus() == 0 && user.getUserRole() == 1).count(); // 正常状态的普通用户
            long inactiveUsers = allUsers.stream().filter(user -> user.getUserStatus() == 1 && user.getUserRole() == 1).count(); // 禁用状态的普通用户
            long adminUsers = allUsers.stream().filter(user -> user.getUserRole() == 0).count();
            
            // 计算今日新增用户（这里简化处理，实际应该根据创建时间判断）
            long todayNewUsers = 0; // 暂时设为0，需要根据实际需求实现
            
            stats.put("totalUsers", totalUsers);
            stats.put("activeUsers", activeUsers);
            stats.put("inactiveUsers", inactiveUsers);
            stats.put("adminUsers", adminUsers);
            stats.put("todayNewUsers", todayNewUsers);
            
            // 获取课程统计
            List<Course> allCourses = courseService.getAllCourses();
            stats.put("totalCourses", allCourses.size());
            
            // 获取学校统计
            List<School> allSchools = schoolMapper.findAll();
            stats.put("totalSchools", allSchools.size());
            
            // 获取教师统计
            List<Teacher> allTeachers = teacherMapper.findAll();
            stats.put("totalTeachers", allTeachers.size());
            
            // 获取评论统计 - 基于comment_table_registry表
            List<Map<String, Object>> commentRegistry = dynamicCommentRepository.getCommentTableRegistry();
            long coursesWithComments = commentRegistry.size(); // 有评论的课程数
            
            long totalComments = 0;
            double totalRating = 0.0;
            int ratingCount = 0;
            
            // 遍历所有有评论的课程，统计总评论数和平均评分
            for (Map<String, Object> registry : commentRegistry) {
                Integer courseId = (Integer) registry.get("course_id");
                if (courseId != null) {
                    Map<String, Object> commentStats = dynamicCommentRepository.getCommentStats(courseId);
                    Long courseComments = (Long) commentStats.get("totalComments");
                    Double avgRating = (Double) commentStats.get("avgRating");
                    
                    if (courseComments != null) {
                        totalComments += courseComments;
                    }
                    
                    if (avgRating != null && avgRating > 0) {
                        totalRating += avgRating;
                        ratingCount++;
                    }
                }
            }
            
            double averageRating = ratingCount > 0 ? totalRating / ratingCount : 0.0;
            
            stats.put("coursesWithComments", coursesWithComments);
            stats.put("totalComments", totalComments);
            stats.put("averageRating", Math.round(averageRating * 100.0) / 100.0); // 保留两位小数
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有用户列表
     */
    @GetMapping("/users")
    public Result<List<User>> getAllUsers(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) String status,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        List<User> users = userService.getAllUsers();
        
        // 根据搜索条件过滤用户
        if (keyword != null && !keyword.trim().isEmpty()) {
            String searchKeyword = keyword.trim().toLowerCase();
            users = users.stream()
                .filter(user -> 
                    (user.getUserName() != null && user.getUserName().toLowerCase().contains(searchKeyword)) ||
                    (user.getUserAccount() != null && user.getUserAccount().toLowerCase().contains(searchKeyword)) ||
                    (user.getUserEmail() != null && user.getUserEmail().toLowerCase().contains(searchKeyword))
                )
                .collect(java.util.stream.Collectors.toList());
        }
        
        // 根据角色过滤
        if (role != null && !role.trim().isEmpty()) {
            Integer roleValue = Integer.parseInt(role);
            users = users.stream()
                .filter(user -> user.getUserRole().equals(roleValue))
                .collect(java.util.stream.Collectors.toList());
        }
        
        // 根据状态过滤
        if (status != null && !status.trim().isEmpty()) {
            Integer statusValue = Integer.parseInt(status);
            users = users.stream()
                .filter(user -> user.getUserStatus().equals(statusValue))
                .collect(java.util.stream.Collectors.toList());
        }
        
        return Result.success(users);
    }

    /**
     * 根据角色获取用户列表
     */
    @GetMapping("/users/role/{role}")
    public Result<List<User>> getUsersByRole(@PathVariable Integer role, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        List<User> users = userService.getUsersByRole(role);
        return Result.success(users);
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/users/{userId}/status")
    public Result<String> updateUserStatus(@PathVariable Integer userId, 
                                          @RequestBody Map<String, Integer> statusData,
                                          HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        Integer status = statusData.get("status");
        if (status == null) {
            return Result.error("状态参数不能为空");
        }
        
        boolean success = userService.updateUserStatus(userId, status);
        if (success) {
            return Result.success("用户状态更新成功");
        } else {
            return Result.error("用户状态更新失败");
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/users/{userId}")
    public Result<String> deleteUser(@PathVariable Integer userId, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        Integer currentUserId = (Integer) request.getAttribute("userId");
        if (userId.equals(currentUserId)) {
            return Result.error("不能删除自己的账号");
        }
        
        boolean success = userService.deleteUser(userId);
        if (success) {
            return Result.success("用户删除成功");
        } else {
            return Result.error("用户删除失败");
        }
    }

    /**
     * 获取课程列表（管理员功能）
     */
    @GetMapping("/courses")
    public Result<Map<String, Object>> getAllCourses(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            List<Course> allCourses = courseService.getAllCoursesWithDetails();
            
            // 关键词搜索过滤
            if (keyword != null && !keyword.trim().isEmpty()) {
                String searchKeyword = keyword.trim().toLowerCase();
                allCourses = allCourses.stream()
                    .filter(course -> 
                        (course.getCourseName() != null && course.getCourseName().toLowerCase().contains(searchKeyword)) ||
                        (course.getCourseId() != null && course.getCourseId().toString().contains(searchKeyword))
                    )
                    .collect(java.util.stream.Collectors.toList());
            }
            
            // 为每个课程添加评论数量和同步状态信息
            List<Map<String, Object>> coursesWithStats = new java.util.ArrayList<>();
            for (Course course : allCourses) {
                Map<String, Object> courseMap = new HashMap<>();
                courseMap.put("courseId", course.getCourseId());
                courseMap.put("courseName", course.getCourseName());
                courseMap.put("enrollmentCount", course.getEnrollmentCount());
                courseMap.put("imageUrl", course.getImageUrl());
                courseMap.put("courseUrl", course.getCourseUrl());
                courseMap.put("createTime", course.getCreateTime());
                courseMap.put("updateTime", course.getUpdateTime());
                courseMap.put("category", course.getCategory());
                courseMap.put("school", course.getSchool());
                courseMap.put("teacher", course.getTeacher());
                
                // 获取评论数量
                Long commentCount = dynamicCommentRepository.countByCourseId(course.getCourseId());
                courseMap.put("commentCount", commentCount != null ? commentCount : 0L);
                
                // 获取同步状态（检查评论表是否存在）
                boolean hasSynced = dynamicCommentRepository.isCommentTableExists(course.getCourseId());
                courseMap.put("syncStatus", hasSynced ? "已同步" : "未同步");
                
                coursesWithStats.add(courseMap);
            }
            
            // 分页处理
            int total = coursesWithStats.size();
            int startIndex = (page - 1) * size;
            int endIndex = Math.min(startIndex + size, total);
            
            List<Map<String, Object>> paginatedCourses;
            if (startIndex >= total) {
                paginatedCourses = new java.util.ArrayList<>();
            } else {
                paginatedCourses = coursesWithStats.subList(startIndex, endIndex);
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("list", paginatedCourses);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取课程列表失败: " + e.getMessage());
        }
    }

    /**
     * 同步课程数据（管理员功能）
     */
    @PostMapping("/sync-courses")
    public Result<String> syncCourses(HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            String result = courseService.syncCourses();
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("同步课程数据失败: " + e.getMessage());
        }
    }

    /**
     * 同步评论数据（管理员功能）
     */
    @PostMapping("/sync-comments/{courseId}")
    public Result<String> syncComments(@PathVariable Integer courseId, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            commentService.syncCommentsFromPython(courseId);
            return Result.success("评论同步成功");
        } catch (Exception e) {
            return Result.error("同步评论数据失败: " + e.getMessage());
        }
    }

    /**
     * 生成词云（管理员功能）
     */
    @PostMapping("/generate-wordcloud/{courseId}")
    public Result<String> generateWordcloud(@PathVariable Integer courseId, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            commentService.generateWordcloud(courseId);
            return Result.success("词云生成成功");
        } catch (Exception e) {
            return Result.error("生成词云失败: " + e.getMessage());
        }
    }

    /**
     * 分析情感倾向（管理员功能）
     */
    @PostMapping("/analyze-sentiment/{courseId}")
    public Result<String> analyzeSentiment(@PathVariable Integer courseId, HttpServletRequest request) {
        Integer userRole = (Integer) request.getAttribute("userRole");
        if (userRole == null || userRole != 0) {
            return Result.error("权限不足");
        }
        
        try {
            commentService.analyzeSentiment(courseId);
            return Result.success("情感分析成功");
        } catch (Exception e) {
            return Result.error("分析情感倾向失败: " + e.getMessage());
        }
    }
}
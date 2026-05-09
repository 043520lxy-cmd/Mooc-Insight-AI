package com.mooc.service;

import com.mooc.entity.Course;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 评论同步服务，专门处理课程评论的同步
 */
@Service
public class CommentSyncService implements CommandLineRunner {

    @Autowired
    private CommentService commentService;
    
    @Autowired
    private CourseService courseService;
    
    /**
     * 是否在应用启动时自动同步所有评论
     */
    @Value("${mooc.comment.auto-sync:false}")
    private boolean autoSyncOnStartup;
    
    /**
     * 记录正在同步的课程ID
     */
    private static final Map<Integer, Boolean> courseSyncStatus = new HashMap<>();
    
    /**
     * 获取课程同步状态
     */
    public boolean isCourseInSync(Integer courseId) {
        return courseSyncStatus.getOrDefault(courseId, false);
    }
    
    /**
     * 同步指定课程的评论
     */
    public void syncCourseComments(Integer courseId) {
        try {
            // 记录同步状态
            courseSyncStatus.put(courseId, true);
            
            // 同步评论
            commentService.syncCommentsFromPython(courseId);
            
            // 更新状态
            courseSyncStatus.put(courseId, false);
        } catch (Exception e) {
            // 更新状态
            courseSyncStatus.put(courseId, false);
            throw e;
        }
    }
    
    @Override
    public void run(String... args) throws Exception {
        System.out.println("\n\n");
        System.out.println("============================================================");
        System.out.println("                      评论同步服务初始化                       ");
        System.out.println("------------------------------------------------------------");
        System.out.println(" 自动同步评论功能: " + (autoSyncOnStartup ? "[ 已启用 ]" : "[ 未启用 ]"));
        System.out.println(" 配置位置: application.properties 中的 mooc.comment.auto-sync 属性");
        System.out.println("============================================================");
        System.out.println("\n\n");
        
        if (autoSyncOnStartup) {
            System.out.println("系统启动，准备自动同步所有课程评论数据...");
            
            // 使用异步执行，不阻塞应用启动
            CompletableFuture.runAsync(() -> {
                try {
                    // 等待20秒再开始同步，确保应用完全启动
                    System.out.println("等待20秒后开始同步...");
                    Thread.sleep(20000);
                    
                    System.out.println("正在获取所有课程信息...");
                    List<Course> courses = courseService.getAllCourses();
                    
                    if (courses == null || courses.isEmpty()) {
                        System.out.println("警告：未找到任何课程，请确保数据库中存在课程数据");
                        return;
                    }
                    
                    System.out.println("找到 " + courses.size() + " 门课程，开始同步评论...");
                    
                    for (Course course : courses) {
                        try {
                            System.out.println("开始同步课程评论: " + course.getCourseId() + " - " + course.getCourseName());
                            syncCourseComments(course.getCourseId());
                            System.out.println("成功同步课程评论: " + course.getCourseId() + " - " + course.getCourseName());
                        } catch (Exception e) {
                            System.err.println("同步课程评论失败: " + course.getCourseId() + " - " + course.getCourseName() + ", 错误: " + e.getMessage());
                            e.printStackTrace();
                        }
                    }
                    
                    System.out.println("所有课程评论同步完成！");
                } catch (Exception e) {
                    System.err.println("自动同步所有评论数据时发生错误: " + e.getMessage());
                    e.printStackTrace();
                }
            });
            
            System.out.println("异步同步任务已启动，请等待同步完成...");
        }
    }
}
package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.Comment;
import com.mooc.entity.Course;
import com.mooc.service.CommentService;
import com.mooc.service.CommentSyncService;
import com.mooc.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;
    
    @Autowired
    private CourseService courseService;
    
    @Autowired
    private CommentSyncService commentSyncService;
    
    @GetMapping("/course/{courseId}")
    public Result<List<Comment>> getCommentsByCourseId(@PathVariable Integer courseId) {
        return Result.success(commentService.getCommentsByCourseId(courseId));
    }
    
    /**
     * 检查评论同步状态
     * @param courseId 课程ID
     * @return 同步状态
     */
    @GetMapping("/sync-status/{courseId}")
    public Result<Boolean> getSyncStatus(@PathVariable Integer courseId) {
        // 从CommentSyncService获取同步状态
        boolean inProgress = commentSyncService.isCourseInSync(courseId);
        return Result.success(inProgress);
    }
    
    @PostMapping("/sync/{courseId}")
    public Result<String> syncCommentsFromPython(@PathVariable Integer courseId) {
        try {
            // 使用异步方式处理，避免请求超时
            CompletableFuture.runAsync(() -> {
                try {
                    // 使用CommentSyncService同步评论
                    commentSyncService.syncCourseComments(courseId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            return Result.success("同步评论数据请求已提交，正在后台处理中");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
    
    /**
     * 批量同步所有课程的评论数据
     * @return 同步结果
     */
    @PostMapping("/sync-all")
    public Result<String> syncAllCourseComments() {
        try {
            // 完全异步处理所有课程同步
            CompletableFuture.runAsync(() -> {
                try {
                    List<Course> courses = courseService.getAllCourses();
                    for (Course course : courses) {
                        try {
                            // 使用CommentSyncService同步评论
                            commentSyncService.syncCourseComments(course.getCourseId());
                            System.out.println("成功同步课程评论: " + course.getCourseId() + " - " + course.getCourseName());
                        } catch (Exception e) {
                            System.err.println("同步课程评论失败: " + course.getCourseId() + " - " + course.getCourseName() + ", 错误: " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            
            return Result.success("批量同步评论请求已提交，正在后台处理中，这可能需要较长时间");
        } catch (Exception e) {
            return Result.error("提交批量同步请求失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取评论时间分布数据
     * @param courseId 课程ID
     * @return 评论时间分布数据
     */
    @GetMapping("/time-analysis/{courseId}")
    public Result<Map<String, Object>> getCommentTimeAnalysis(@PathVariable Integer courseId) {
        try {
            Map<String, Object> analysisData = commentService.getCommentTimeAnalysis(courseId);
            return Result.success(analysisData);
        } catch (Exception e) {
            return Result.error("获取评论时间分析数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 触发对指定课程评论的时间分析
     * @param courseId 课程ID
     * @return 分析结果
     */
    @PostMapping("/analyze-time/{courseId}")
    public Result<String> analyzeCommentTime(@PathVariable Integer courseId) {
        try {
            // 异步执行分析
            CompletableFuture.runAsync(() -> {
                try {
                    commentService.analyzeCommentTime(courseId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            
            return Result.success("评论时间分析请求已提交，正在后台处理中");
        } catch (Exception e) {
            return Result.error("提交评论时间分析请求失败: " + e.getMessage());
        }
    }
    
    // 评论过滤功能已移除
    
    /**
     * 获取评论词云数据
     * @param courseId 课程ID
     * @return 词云数据
     */
    @GetMapping("/wordcloud/{courseId}")
    public Result<Map<String, Object>> getCommentWordcloud(@PathVariable Integer courseId) {
        try {
            Map<String, Object> wordcloudData = commentService.getCommentWordcloud(courseId);
            return Result.success(wordcloudData);
        } catch (Exception e) {
            return Result.error("获取评论词云数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 触发评论词云生成
     * @param courseId 课程ID
     * @return 处理结果
     */
    @PostMapping("/generate-wordcloud/{courseId}")
    public Result<String> generateWordcloud(@PathVariable Integer courseId) {
        try {
            // 异步执行词云生成
            CompletableFuture.runAsync(() -> {
                try {
                    commentService.generateWordcloud(courseId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            
            return Result.success("词云生成请求已提交，正在后台处理中");
        } catch (Exception e) {
            return Result.error("提交词云生成请求失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取评论情感分析数据
     * @param courseId 课程ID
     * @return 情感分析数据
     */
    @GetMapping("/sentiment-analysis/{courseId}")
    public Result<Map<String, Object>> getSentimentAnalysis(@PathVariable Integer courseId) {
        try {
            Map<String, Object> analysisData = commentService.getCommentSentimentAnalysis(courseId);
            return Result.success(analysisData);
        } catch (Exception e) {
            return Result.error("获取情感分析数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 触发评论情感分析
     * @param courseId 课程ID
     * @return 分析结果
     */
    @PostMapping("/analyze-sentiment/{courseId}")
    public Result<String> analyzeSentiment(@PathVariable Integer courseId) {
        try {
            // 异步执行情感分析
            CompletableFuture.runAsync(() -> {
                try {
                    commentService.analyzeSentiment(courseId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            
            return Result.success("情感分析请求已提交，正在后台处理中");
        } catch (Exception e) {
            return Result.error("提交情感分析请求失败: " + e.getMessage());
        }
    }
}
package com.mooc.service;

import com.mooc.entity.Comment;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CommentService {
    
    List<Comment> getCommentsByCourseId(Integer courseId);
    
    List<Comment> getCommentsByCourseIdOrderByTime(Integer courseId);
    
    List<Comment> getCommentsByCourseIdAndTimeRange(Integer courseId, LocalDateTime startTime, LocalDateTime endTime);
    
    List<Comment> getCommentsByCourseIdAndMinRating(Integer courseId, Integer minRating);
    
    Long getCommentCountByCourseId(Integer courseId);
    
    Double getAverageRatingByCourseId(Integer courseId);
    
    Comment saveComment(Comment comment);
    
    void syncCommentsFromPython(Integer courseId);
    
    /**
     * 获取评论时间分析数据
     * @param courseId 课程ID
     * @return 时间分析数据
     */
    Map<String, Object> getCommentTimeAnalysis(Integer courseId);
    
    /**
     * 执行评论时间分析
     * @param courseId 课程ID
     * @throws Exception 分析过程中的异常
     */
    void analyzeCommentTime(Integer courseId) throws Exception;
    
    // 评论过滤功能已移除
    
    /**
     * 获取评论词云数据
     * @param courseId 课程ID
     * @return 词云数据
     */
    Map<String, Object> getCommentWordcloud(Integer courseId);
    
    /**
     * 生成评论词云
     * @param courseId 课程ID
     * @throws Exception 生成过程中的异常
     */
    void generateWordcloud(Integer courseId) throws Exception;
    
    /**
     * 获取评论情感分析数据
     * @param courseId 课程ID
     * @return 情感分析数据
     */
    Map<String, Object> getCommentSentimentAnalysis(Integer courseId);
    
    /**
     * 执行评论情感分析
     * @param courseId 课程ID
     * @throws Exception 分析过程中的异常
     */
    void analyzeSentiment(Integer courseId) throws Exception;
}
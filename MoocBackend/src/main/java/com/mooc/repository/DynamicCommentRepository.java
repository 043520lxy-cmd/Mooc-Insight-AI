package com.mooc.repository;

import com.mooc.entity.Comment;
import com.mooc.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 动态评论Repository - 支持分表查询
 * 根据课程ID动态查询对应的评论表
 */
@Repository
public class DynamicCommentRepository {

    @Autowired
    private CommentMapper commentMapper;

    /**
     * 检查指定课程的评论表是否存在
     */
    public boolean isCommentTableExists(Integer courseId) {
        String tableName = getTableName(courseId);
        return commentMapper.isCommentTableExists(tableName);
    }

    /**
     * 创建指定课程的评论表
     */
    public void createCommentTable(Integer courseId) {
        if (isCommentTableExists(courseId)) {
            return; // 表已存在
        }

        String tableName = getTableName(courseId);
        commentMapper.createCommentTable(tableName);
    }



    /**
     * 保存评论到指定课程的评论表
     */
    public Comment saveComment(Comment comment) {
        Integer courseId = comment.getCourseId();
        String tableName = getTableName(courseId);
        
        // 确保表存在
        if (!isCommentTableExists(courseId)) {
            createCommentTable(courseId);
        }
        
        // 设置时间戳
        LocalDateTime now = LocalDateTime.now();
        comment.setCreateTime(now);
        comment.setUpdateTime(now);
        
        commentMapper.insertIntoTable(tableName, comment);
        
        // 更新注册表中的评论数量
        updateCommentCount(courseId);
        
        return comment;
    }

    /**
     * 根据课程ID查询所有评论
     */
    public List<Comment> findAllByCourseId(Integer courseId) {
        if (!isCommentTableExists(courseId)) {
            return List.of();
        }
        
        String tableName = getTableName(courseId);
        return commentMapper.findCommentsByTable(tableName);
    }

    /**
     * 统计指定课程的评论数量
     */
    public Long countByCourseId(Integer courseId) {
        if (!isCommentTableExists(courseId)) {
            return 0L;
        }

        String tableName = getTableName(courseId);
        return commentMapper.countCommentsByTable(tableName);
    }

    /**
     * 获取课程评论统计信息
     */
    public Map<String, Object> getCommentStats(Integer courseId) {
        if (!isCommentTableExists(courseId)) {
            return Map.of(
                "totalComments", 0L,
                "avgRating", 0.0,
                "latestCommentTime", null,
                "earliestCommentTime", null
            );
        }

        // 使用基本的评论列表来计算统计信息
        List<Comment> comments = findAllByCourseId(courseId);
        if (comments.isEmpty()) {
            return Map.of(
                "totalComments", 0L,
                "avgRating", 0.0,
                "latestCommentTime", null,
                "earliestCommentTime", null
            );
        }

        double avgRating = comments.stream().mapToInt(Comment::getMark).average().orElse(0.0);
        LocalDateTime latestTime = comments.stream().map(Comment::getCommentTime).max(LocalDateTime::compareTo).orElse(null);
        LocalDateTime earliestTime = comments.stream().map(Comment::getCommentTime).min(LocalDateTime::compareTo).orElse(null);

        return Map.of(
            "totalComments", (long) comments.size(),
            "avgRating", avgRating,
            "latestCommentTime", latestTime,
            "earliestCommentTime", earliestTime
        );
    }

    /**
     * 根据评分查询评论
     */
    public List<Comment> findByCourseIdAndMark(Integer courseId, Integer mark) {
        if (!isCommentTableExists(courseId)) {
            return List.of();
        }

        // 先获取所有评论，然后过滤
        List<Comment> allComments = findAllByCourseId(courseId);
        return allComments.stream()
            .filter(comment -> comment.getMark().equals(mark))
            .sorted((c1, c2) -> c2.getCommentTime().compareTo(c1.getCommentTime()))
            .toList();
    }

    /**
     * 根据关键词搜索评论内容
     */
    public List<Comment> searchCommentsByKeyword(Integer courseId, String keyword) {
        if (!isCommentTableExists(courseId)) {
            return List.of();
        }

        // 先获取所有评论，然后过滤
        List<Comment> allComments = findAllByCourseId(courseId);
        return allComments.stream()
            .filter(comment -> comment.getContext() != null && comment.getContext().contains(keyword))
            .sorted((c1, c2) -> c2.getCommentTime().compareTo(c1.getCommentTime()))
            .toList();
    }

    /**
     * 更新注册表中的评论数量
     */
    private void updateCommentCount(Integer courseId) {
        String tableName = getTableName(courseId);
        Long count = commentMapper.countCommentsByTable(tableName);
        commentMapper.updateCommentCount(courseId, count.intValue());
    }

    /**
     * 删除指定课程的所有评论
     */
    public void deleteAllByCourseId(Integer courseId) {
        if (!isCommentTableExists(courseId)) {
            return;
        }
        
        String tableName = getTableName(courseId);
        commentMapper.deleteAllCommentsByTable(tableName);
        
        // 更新注册表中的评论数量
        updateCommentCount(courseId);
    }

    /**
     * 获取评论表注册信息
     */
    public List<Map<String, Object>> getCommentTableRegistry() {
        return commentMapper.getCommentTableRegistry();
    }

    /**
     * 生成表名
     */
    private String getTableName(Integer courseId) {
        return "comment_course_" + courseId;
    }

}
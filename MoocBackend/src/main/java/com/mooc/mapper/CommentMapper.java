package com.mooc.mapper;

import com.mooc.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CommentMapper {
    
    // 基本CRUD操作
    List<Comment> findAll();
    
    Comment findById(@Param("commentId") Integer commentId);
    
    List<Comment> findByCourseId(@Param("courseId") Integer courseId);
    
    int insert(Comment comment);
    
    int update(Comment comment);
    
    int deleteById(@Param("commentId") Integer commentId);
    
    // 动态分表相关操作
    boolean isCommentTableExists(@Param("tableName") String tableName);
    
    void createCommentTable(@Param("tableName") String tableName);
    
    List<Comment> findByCourseIdFromTable(@Param("tableName") String tableName, 
                                          @Param("offset") int offset, 
                                          @Param("limit") int limit);
    
    Long countByCourseIdFromTable(@Param("tableName") String tableName);
    
    List<Comment> findAllByCourseIdFromTable(@Param("tableName") String tableName);
    
    @org.apache.ibatis.annotations.MapKey("total_comments")
    Map<String, Object> getCommentStatsFromTable(@Param("tableName") String tableName);
    
    List<Comment> findByCourseIdAndMarkFromTable(@Param("tableName") String tableName, 
                                                  @Param("mark") Integer mark);
    
    List<Comment> searchCommentsByKeywordFromTable(@Param("tableName") String tableName, 
                                                    @Param("keyword") String keyword);
    
    int insertIntoTable(@Param("tableName") String tableName, @Param("comment") Comment comment);
    
    // 评论表注册相关
    void insertCommentTableRegistry(@Param("courseId") Integer courseId, 
                                    @Param("tableName") String tableName);
    
    @org.apache.ibatis.annotations.MapKey("course_id")
    List<Map<String, Object>> getAllCommentTables();
    
    // 新增缺少的方法
    List<Comment> findCommentsByTable(@Param("tableName") String tableName);
    
    Long countCommentsByTable(@Param("tableName") String tableName);
    
    void deleteAllCommentsByTable(@Param("tableName") String tableName);
    
    @org.apache.ibatis.annotations.MapKey("course_id")
    List<Map<String, Object>> getCommentTableRegistry();
    
    void updateCommentCount(@Param("courseId") Integer courseId, @Param("count") Integer count);
}
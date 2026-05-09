package com.mooc.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.mooc.entity.Comment;
import com.mooc.mapper.CommentMapper;
import com.mooc.repository.DynamicCommentRepository;
import com.mooc.service.CommentService;
import com.mooc.utils.PythonRunner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
// URLEncoder导入已移除，不再需要用于API调用

@Service
public class CommentServiceImpl implements CommentService {

    @Autowired
    private PythonRunner pythonRunner;
    
    @Autowired
    private CommentMapper commentMapper;
    
    @Autowired
    private DynamicCommentRepository dynamicCommentRepository;
    
    // Python数据路径配置已移除
    
    // 百度智能云API配置
    // 使用Python脚本进行情感分析
    
    @Override
    public List<Comment> getCommentsByCourseId(Integer courseId) {
        // 使用动态分表查询
        return dynamicCommentRepository.findAllByCourseId(courseId);
    }
    
    @Override
    public List<Comment> getCommentsByCourseIdOrderByTime(Integer courseId) {
        // 与getCommentsByCourseId方法相同，因为动态查询默认按时间倒序
        return getCommentsByCourseId(courseId);
    }
    
    @Override
    public List<Comment> getCommentsByCourseIdAndTimeRange(Integer courseId, LocalDateTime startTime, LocalDateTime endTime) {
        // 使用动态分表查询，暂时返回所有评论
        return dynamicCommentRepository.findAllByCourseId(courseId);
    }
    
    @Override
    public List<Comment> getCommentsByCourseIdAndMinRating(Integer courseId, Integer minRating) {
        // 使用动态分表查询按评分过滤
        return dynamicCommentRepository.findByCourseIdAndMark(courseId, minRating);
    }
    
    @Override
    public Long getCommentCountByCourseId(Integer courseId) {
        // 使用动态分表查询统计数量
        return dynamicCommentRepository.countByCourseId(courseId);
    }
    
    @Override
    public Double getAverageRatingByCourseId(Integer courseId) {
        // 使用动态分表查询获取统计信息
        Map<String, Object> stats = dynamicCommentRepository.getCommentStats(courseId);
        Object avgRating = stats.get("avg_rating");
        return avgRating != null ? ((Number) avgRating).doubleValue() : 0.0;
    }
    

    
    /**
     * 根据关键词搜索评论
     */
    public List<Comment> searchCommentsByKeyword(Integer courseId, String keyword) {
        return dynamicCommentRepository.searchCommentsByKeyword(courseId, keyword);
    }
    
    /**
     * 获取评论统计信息
     */
    public Map<String, Object> getCommentStatistics(Integer courseId) {
        return dynamicCommentRepository.getCommentStats(courseId);
    }
    
    @Override
    public Comment saveComment(Comment comment) {
        return dynamicCommentRepository.saveComment(comment);
    }
    
    /**
     * 同步课程评论 - 从Python获取并保存到数据库
     */
    @Override
    public void syncCommentsFromPython(Integer courseId) {
        System.out.println("开始同步课程ID " + courseId + " 的评论数据");
        
        try {
            // 执行MySQL版本的Python脚本获取评论数据
            System.out.println("执行MySQL版本Python脚本获取评论数据...");
            
            // 记录Python执行的输出内容，用于调试
            String output = pythonRunner.runScript("get_comments_mysql.py", courseId.toString());
            System.out.println("Python脚本执行完成，输出内容长度: " + output.length());
            
            // 检查是否成功创建了评论表
            boolean tableExists = dynamicCommentRepository.isCommentTableExists(courseId);
            if (!tableExists) {
                System.err.println("评论表未创建成功");
                System.err.println("Python脚本输出: " + output);
                throw new RuntimeException("评论表未创建成功，请检查Python脚本输出日志");
            }
            
            // 验证表中是否有数据
            Long commentCount = dynamicCommentRepository.countByCourseId(courseId);
            System.out.println("成功同步评论数据，共有 " + commentCount + " 条评论");
            
            System.out.println("评论数据同步完成，已保存到数据库表: comments_" + courseId);
            
        } catch (Exception e) {
            String errorMessage = "同步评论数据时发生错误: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace();
            throw new RuntimeException(errorMessage, e);
        }
    }
    
    /**
     * 获取评论时间分析数据
     * @param courseId 课程ID
     * @return 时间分析数据
     */
    @Override
    public Map<String, Object> getCommentTimeAnalysis(Integer courseId) {
        try {
            // 直接从数据库查询评论数据进行分析
            List<Comment> comments = dynamicCommentRepository.findAllByCourseId(courseId);
            
            Map<String, Object> result = new HashMap<>();
            Map<String, Integer> hourly = new HashMap<>();
            
            // 初始化24小时的统计
            for (int i = 0; i < 24; i++) {
                hourly.put(String.valueOf(i), 0);
            }
            
            int totalComments = comments.size();
            double avgRating = 0.0;
            
            if (!comments.isEmpty()) {
                // 统计每小时的评论数量
                for (Comment comment : comments) {
                    if (comment.getCommentTime() != null) {
                        int hour = comment.getCommentTime().getHour();
                        hourly.put(String.valueOf(hour), hourly.get(String.valueOf(hour)) + 1);
                    }
                }
                
                // 计算平均评分
                double totalRating = comments.stream()
                    .filter(c -> c.getMark() != null && c.getMark() >= 0 && c.getMark() <= 5)
                    .mapToDouble(c -> c.getMark().doubleValue())
                    .sum();
                long validRatingCount = comments.stream()
                    .filter(c -> c.getMark() != null && c.getMark() >= 0 && c.getMark() <= 5)
                    .count();
                
                if (validRatingCount > 0) {
                    avgRating = Math.round(totalRating / validRatingCount * 10.0) / 10.0;
                }
            }
            
            result.put("hourly", hourly);
            result.put("total_comments", totalComments);
            result.put("avg_rating", avgRating);
            
            return result;
        } catch (Exception e) {
            System.err.println("获取评论时间分析数据失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回空数据
            Map<String, Object> emptyData = new HashMap<>();
            emptyData.put("error", e.getMessage());
            emptyData.put("hourly", new HashMap<>());
            emptyData.put("total_comments", 0);
            emptyData.put("avg_rating", 0.0);
            return emptyData;
        }
    }
    
    /**
     * 执行评论时间分析
     * @param courseId 课程ID
     * @throws Exception 分析过程中的异常
     */
    @Override
    public void analyzeCommentTime(Integer courseId) throws Exception {
        System.out.println("开始分析课程ID " + courseId + " 的评论时间分布");
        
        try {
            // 现在直接使用数据库查询，不需要额外的分析步骤
            // 分析逻辑已经集成到getCommentTimeAnalysis方法中
            Map<String, Object> analysisResult = getCommentTimeAnalysis(courseId);
            
            if (analysisResult.containsKey("error")) {
                throw new RuntimeException("分析评论时间失败: " + analysisResult.get("error"));
            }
            
            System.out.println("评论时间分析完成，共分析了 " + analysisResult.get("total_comments") + " 条评论");
        } catch (Exception e) {
            String errorMessage = "分析评论时间失败: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace();
            throw new RuntimeException(errorMessage, e);
        }
    }
    
    // 评论过滤功能已移除

    /**
     * 获取评论词云数据
     * @param courseId 课程ID
     * @return 词云数据
     */
    @Override
    public Map<String, Object> getCommentWordcloud(Integer courseId) {
        try {
            // 从Python脚本生成的JSON文件读取词云数据
            String pythonDir = System.getProperty("user.dir") + "/python";
            String wordcloudFile = pythonDir + "/wordcloud_images/wordcloud_" + courseId + ".json";
            
            File file = new File(wordcloudFile);
            if (!file.exists()) {
                // 如果文件不存在，返回空数据
                Map<String, Object> result = new HashMap<>();
                result.put("course_id", courseId);
                result.put("total_comments", 0);
                result.put("word_counts", new ArrayList<>());
                result.put("message", "词云数据文件不存在，请先生成词云");
                return result;
            }
            
            // 读取JSON文件
            String jsonContent = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JSONObject jsonData = JSON.parseObject(jsonContent);
            
            Map<String, Object> result = new HashMap<>();
            result.put("course_id", courseId);
            result.put("total_comments", jsonData.getIntValue("total_comments"));
            result.put("word_counts", jsonData.getJSONArray("word_counts"));
            result.put("message", "词云数据读取成功");
            
            return result;
        } catch (Exception e) {
            System.err.println("获取评论词云数据失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回错误信息
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("error", e.getMessage());
            errorData.put("course_id", courseId);
            errorData.put("total_comments", 0);
            errorData.put("word_counts", new ArrayList<>());
            return errorData;
        }
    }

    /**
     * 生成评论词云
     * @param courseId 课程ID
     * @throws Exception 生成过程中的异常
     */
    @Override
    public void generateWordcloud(Integer courseId) throws Exception {
        System.out.println("开始为课程ID " + courseId + " 生成评论词云");
        
        try {
            // 调用Python脚本生成词云
            String output = pythonRunner.runScript("comment_wordcloud.py", courseId.toString());
            System.out.println("Python词云脚本执行完成: " + output);
            
            System.out.println("评论词云生成完成，课程ID: " + courseId);
        } catch (Exception e) {
            String errorMessage = "生成评论词云失败: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace();
            throw new RuntimeException(errorMessage, e);
        }
    }
    
    /**
     * 获取评论情感分析数据
     * @param courseId 课程ID
     * @return 情感分析数据
     */
    @Override
    public Map<String, Object> getCommentSentimentAnalysis(Integer courseId) {
        try {
            // 从Python脚本生成的JSON文件读取情感分析数据
            String pythonDir = System.getProperty("user.dir") + "/python";
            String sentimentFile = pythonDir + "/sentiment_analysis/sentiment_analysis_" + courseId + ".json";
            
            File file = new File(sentimentFile);
            if (!file.exists()) {
                // 如果文件不存在，返回空数据
                Map<String, Object> result = new HashMap<>();
                result.put("course_id", courseId);
                result.put("total_comments", 0);
                result.put("filtered_comments_count", 0);
                result.put("ignored_comments_count", 0);
                result.put("sentiment_distribution", new HashMap<>());
                result.put("avg_sentiment_score", 0.0);
                result.put("detailed_results", new ArrayList<>());
                result.put("valid_analysis_count", 0);
                result.put("message", "情感分析数据文件不存在，请先执行情感分析");
                return result;
            }
            
            // 读取JSON文件
            String jsonContent = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
            JSONObject jsonData = JSON.parseObject(jsonContent);
            
            Map<String, Object> result = new HashMap<>();
            result.put("course_id", courseId);
            result.put("total_comments", jsonData.getIntValue("total_comments"));
            result.put("filtered_comments_count", jsonData.getIntValue("filtered_comments_count"));
            result.put("ignored_comments_count", jsonData.getIntValue("ignored_comments_count"));
            result.put("sentiment_distribution", jsonData.getJSONObject("sentiment_distribution"));
            result.put("avg_sentiment_score", jsonData.getDoubleValue("avg_sentiment_score"));
            result.put("detailed_results", jsonData.getJSONArray("detailed_results"));
            result.put("valid_analysis_count", jsonData.getIntValue("valid_analysis_count"));
            result.put("message", "情感分析数据读取成功");
            
            return result;
        } catch (Exception e) {
            System.err.println("获取评论情感分析数据失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回错误信息
            Map<String, Object> errorData = new HashMap<>();
            errorData.put("error", e.getMessage());
            errorData.put("course_id", courseId);
            errorData.put("total_comments", 0);
            errorData.put("sentiment_distribution", new HashMap<>());
            errorData.put("avg_sentiment_score", 0.0);
            errorData.put("detailed_results", new ArrayList<>());
            return errorData;
        }
    }
    
    /**
     * 执行评论情感分析
     * @param courseId 课程ID
     * @throws Exception 分析过程中的异常
     */
    @Override
    public void analyzeSentiment(Integer courseId) throws Exception {
        System.out.println("开始分析课程ID " + courseId + " 的评论情感倾向");
        
        try {
            // 调用Python脚本进行情感分析
            String output = pythonRunner.runScript("comment_sentiment_analysis.py", courseId.toString());
            System.out.println("Python情感分析脚本执行完成: " + output);
            
            System.out.println("评论情感分析完成，课程ID: " + courseId);
        } catch (Exception e) {
            String errorMessage = "分析评论情感失败: " + e.getMessage();
            System.err.println(errorMessage);
            e.printStackTrace();
            throw new RuntimeException(errorMessage, e);
        }
    }
}
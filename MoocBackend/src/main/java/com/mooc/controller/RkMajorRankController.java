package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkMajorRank;
import com.mooc.service.RkMajorRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 专业排名控制器
 * 提供专业排名相关的API接口
 */
@RestController
@RequestMapping("/api/major-rank")
public class RkMajorRankController {
    
    @Autowired
    private RkMajorRankService rkMajorRankService;
    
    /**
     * 获取所有专业排名
     *
     * @return 专业排名列表
     */
    @GetMapping("/all")
    public Result<List<RkMajorRank>> getAllMajorRanks() {
        try {
            List<RkMajorRank> majorRanks = rkMajorRankService.getAllMajorRanks();
            return Result.success(majorRanks);
        } catch (Exception e) {
            return Result.error("获取专业排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID获取专业排名
     *
     * @param schoolId 学校ID
     * @return 专业排名列表
     */
    @GetMapping("/school/{schoolId}")
    public Result<List<RkMajorRank>> getMajorRanksBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            List<RkMajorRank> majorRanks = rkMajorRankService.getMajorRanksBySchoolId(schoolId);
            return Result.success(majorRanks);
        } catch (Exception e) {
            return Result.error("获取学校专业排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学校的专业排名信息（分页）
     *
     * @param schoolId 学校ID
     * @param page 页码
     * @param size 每页大小
     * @return 专业排名分页数据
     */
    @GetMapping("/school/{schoolId}/page")
    public Result<Map<String, Object>> getMajorRanksWithPagination(
            @PathVariable Integer schoolId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            Map<String, Object> result = rkMajorRankService.getMajorRanksWithPagination(schoolId, page, size);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取专业排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学校的前N个专业排名
     *
     * @param schoolId 学校ID
     * @param limit 数量限制
     * @return 专业排名列表
     */
    @GetMapping("/school/{schoolId}/top")
    public Result<List<RkMajorRank>> getTopMajorRanksBySchoolId(
            @PathVariable Integer schoolId,
            @RequestParam(defaultValue = "10") Integer limit) {
        
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        if (limit < 1 || limit > 100) {
            limit = 10;
        }
        
        try {
            List<RkMajorRank> majorRanks = rkMajorRankService.getTopMajorRanksBySchoolId(schoolId, limit);
            return Result.success(majorRanks);
        } catch (Exception e) {
            return Result.error("获取专业排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 统计学校A+专业数量
     *
     * @param schoolId 学校ID
     * @return A+专业数量
     */
    @GetMapping("/school/{schoolId}/aplus-count")
    public Result<Long> countAPlusMajorsBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            Long count = rkMajorRankService.countAPlusMajorsBySchoolId(schoolId);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("获取A+专业数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学校专业等级统计
     *
     * @param schoolId 学校ID
     * @return 专业等级统计列表
     */
    @GetMapping("/school/{schoolId}/level-stats")
    public Result<List<Map<String, Object>>> getMajorLevelStatsBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            List<Map<String, Object>> stats = rkMajorRankService.getMajorLevelStatsBySchoolId(schoolId);
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取专业等级统计失败: " + e.getMessage());
        }
    }
}
package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkSubjectRank;
import com.mooc.service.RkSubjectRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 优势学科控制器
 * 提供优势学科相关的API接口
 */
@RestController
@RequestMapping("/api/subject-rank")
public class RkSubjectRankController {
    
    @Autowired
    private RkSubjectRankService rkSubjectRankService;
    
    /**
     * 根据学校ID获取优势学科
     *
     * @param schoolId 学校ID
     * @return 优势学科列表
     */
    @GetMapping("/school/{schoolId}")
    public Result<List<RkSubjectRank>> getSubjectRanksBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            List<RkSubjectRank> subjectRanks = rkSubjectRankService.getSubjectRanksBySchoolId(schoolId);
            return Result.success(subjectRanks);
        } catch (Exception e) {
            return Result.error("获取学校优势学科失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID和学科名称获取学科排名
     *
     * @param schoolId 学校ID
     * @param subjectName 学科名称
     * @return 学科排名信息
     */
    @GetMapping("/school/{schoolId}/subject/{subjectName}")
    public Result<RkSubjectRank> getSubjectRankBySchoolIdAndSubjectName(
            @PathVariable Integer schoolId, 
            @PathVariable String subjectName) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        if (!StringUtils.hasText(subjectName)) {
            return Result.error("学科名称不能为空");
        }
        
        try {
            RkSubjectRank subjectRank = rkSubjectRankService.getSubjectRankBySchoolIdAndSubjectName(schoolId, subjectName);
            if (subjectRank != null) {
                return Result.success(subjectRank);
            } else {
                return Result.error("未找到指定学校的该学科排名信息");
            }
        } catch (Exception e) {
            return Result.error("获取学科排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学科名称获取所有学校的学科排名
     *
     * @param subjectName 学科名称
     * @return 学科排名列表
     */
    @GetMapping("/subject/{subjectName}")
    public Result<List<RkSubjectRank>> getSubjectRanksBySubjectName(@PathVariable String subjectName) {
        if (!StringUtils.hasText(subjectName)) {
            return Result.error("学科名称不能为空");
        }
        
        try {
            List<RkSubjectRank> subjectRanks = rkSubjectRankService.getSubjectRanksBySubjectName(subjectName);
            return Result.success(subjectRanks);
        } catch (Exception e) {
            return Result.error("获取学科排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学科等级获取学科排名
     *
     * @param subjectLevel 学科等级
     * @return 学科排名列表
     */
    @GetMapping("/level/{subjectLevel}")
    public Result<List<RkSubjectRank>> getSubjectRanksBySubjectLevel(@PathVariable String subjectLevel) {
        if (!StringUtils.hasText(subjectLevel)) {
            return Result.error("学科等级不能为空");
        }
        
        try {
            List<RkSubjectRank> subjectRanks = rkSubjectRankService.getSubjectRanksBySubjectLevel(subjectLevel);
            return Result.success(subjectRanks);
        } catch (Exception e) {
            return Result.error("获取学科排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有学科排名数据
     *
     * @return 所有学科排名数据
     */
    @GetMapping("/all")
    public Result<List<RkSubjectRank>> getAllSubjectRanks() {
        try {
            List<RkSubjectRank> subjectRanks = rkSubjectRankService.getAllSubjectRanks();
            return Result.success(subjectRanks);
        } catch (Exception e) {
            return Result.error("获取所有学科排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID获取A+等级学科数量
     *
     * @param schoolId 学校ID
     * @return A+等级学科数量
     */
    @GetMapping("/school/{schoolId}/aplus-count")
    public Result<Integer> getAPlusSubjectCountBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            Integer count = rkSubjectRankService.getAPlusSubjectCountBySchoolId(schoolId);
            return Result.success(count);
        } catch (Exception e) {
            return Result.error("获取A+等级学科数量失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有学科名称
     *
     * @return 学科名称列表
     */
    @GetMapping("/subject-names")
    public Result<List<String>> getAllSubjectNames() {
        try {
            List<String> subjectNames = rkSubjectRankService.getAllSubjectNames();
            return Result.success(subjectNames);
        } catch (Exception e) {
            return Result.error("获取学科名称失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有学科等级
     *
     * @return 学科等级列表
     */
    @GetMapping("/subject-levels")
    public Result<List<String>> getAllSubjectLevels() {
        try {
            List<String> subjectLevels = rkSubjectRankService.getAllSubjectLevels();
            return Result.success(subjectLevels);
        } catch (Exception e) {
            return Result.error("获取学科等级失败: " + e.getMessage());
        }
    }
}
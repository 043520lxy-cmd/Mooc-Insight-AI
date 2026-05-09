package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkSchoolRank;
import com.mooc.service.RkSchoolRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 学校历年排名控制器
 * 提供学校历年排名相关的API接口
 */
@RestController
@RequestMapping("/api/school-rank")
public class RkSchoolRankController {
    
    @Autowired
    private RkSchoolRankService rkSchoolRankService;
    
    /**
     * 根据学校ID获取历年排名
     *
     * @param schoolId 学校ID
     * @return 历年排名列表
     */
    @GetMapping("/school/{schoolId}")
    public Result<List<RkSchoolRank>> getSchoolRanksBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            List<RkSchoolRank> schoolRanks = rkSchoolRankService.getSchoolRanksBySchoolId(schoolId);
            return Result.success(schoolRanks);
        } catch (Exception e) {
            return Result.error("获取学校历年排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID和年份获取排名
     *
     * @param schoolId 学校ID
     * @param year 年份
     * @return 排名信息
     */
    @GetMapping("/school/{schoolId}/year/{year}")
    public Result<RkSchoolRank> getSchoolRankBySchoolIdAndYear(@PathVariable Integer schoolId, @PathVariable Integer year) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        if (year == null || year <= 0) {
            return Result.error("年份不能为空或无效");
        }
        
        try {
            RkSchoolRank schoolRank = rkSchoolRankService.getSchoolRankBySchoolIdAndYear(schoolId, year);
            if (schoolRank != null) {
                return Result.success(schoolRank);
            } else {
                return Result.error("未找到指定学校在该年份的排名信息");
            }
        } catch (Exception e) {
            return Result.error("获取学校排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据年份获取所有学校排名
     *
     * @param year 年份
     * @return 排名列表
     */
    @GetMapping("/year/{year}")
    public Result<List<RkSchoolRank>> getSchoolRanksByYear(@PathVariable Integer year) {
        if (year == null || year <= 0) {
            return Result.error("年份不能为空或无效");
        }
        
        try {
            List<RkSchoolRank> schoolRanks = rkSchoolRankService.getSchoolRanksByYear(year);
            return Result.success(schoolRanks);
        } catch (Exception e) {
            return Result.error("获取年度学校排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取所有排名数据
     *
     * @return 所有排名数据
     */
    @GetMapping("/all")
    public Result<List<RkSchoolRank>> getAllSchoolRanks() {
        try {
            List<RkSchoolRank> schoolRanks = rkSchoolRankService.getAllSchoolRanks();
            return Result.success(schoolRanks);
        } catch (Exception e) {
            return Result.error("获取所有学校排名失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据学校ID获取最新排名
     *
     * @param schoolId 学校ID
     * @return 最新排名
     */
    @GetMapping("/school/{schoolId}/latest")
    public Result<RkSchoolRank> getLatestSchoolRankBySchoolId(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            RkSchoolRank schoolRank = rkSchoolRankService.getLatestSchoolRankBySchoolId(schoolId);
            if (schoolRank != null) {
                return Result.success(schoolRank);
            } else {
                return Result.error("未找到该学校的排名信息");
            }
        } catch (Exception e) {
            return Result.error("获取学校最新排名失败: " + e.getMessage());
        }
    }
}
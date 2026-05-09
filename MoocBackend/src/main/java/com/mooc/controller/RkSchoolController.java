package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkSchool;
import com.mooc.entity.RkSchoolRank;
import com.mooc.entity.RkSubjectRank;
import com.mooc.entity.Course;
import com.mooc.service.RkSchoolService;
import com.mooc.service.RkSchoolRankService;
import com.mooc.service.RkSubjectRankService;
import com.mooc.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 学校排名控制器
 * 提供学校排名相关的API接口
 */
@RestController
@RequestMapping("/api/school")
public class RkSchoolController {

    @Autowired
    private RkSchoolService rkSchoolService;
    
    @Autowired
    private RkSchoolRankService rkSchoolRankService;
    
    @Autowired
    private RkSubjectRankService rkSubjectRankService;
    
    @Autowired
    private CourseService courseService;

    /**
     * 获取所有学校列表（按排名排序）
     *
     * @return 学校列表
     */
    @GetMapping("/list")
    public Result<List<RkSchool>> getAllSchools() {
        try {
            List<RkSchool> schools = rkSchoolService.getAllSchools();
            return Result.success(schools);
        } catch (Exception e) {
            return Result.error("获取学校列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据学校ID获取学校详情
     *
     * @param id 学校ID
     * @return 学校详情
     */
    @GetMapping("/{id}")
    public Result<RkSchool> getSchoolById(@PathVariable Integer id) {
        if (id == null || id <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            RkSchool school = rkSchoolService.getSchoolById(id);
            if (school != null) {
                return Result.success(school);
            } else {
                return Result.error("学校不存在");
            }
        } catch (Exception e) {
            return Result.error("获取学校详情失败: " + e.getMessage());
        }
    }

    /**
     * 根据学校中文名获取学校信息
     *
     * @param schoolCn 学校中文名
     * @return 学校信息
     */
    @GetMapping("/name/{schoolCn}")
    public Result<RkSchool> getSchoolByName(@PathVariable String schoolCn) {
        if (!StringUtils.hasText(schoolCn)) {
            return Result.error("学校名称不能为空");
        }
        
        try {
            RkSchool school = rkSchoolService.getSchoolByName(schoolCn);
            if (school != null) {
                return Result.success(school);
            } else {
                return Result.error("学校不存在");
            }
        } catch (Exception e) {
            return Result.error("获取学校信息失败: " + e.getMessage());
        }
    }

    /**
     * 分页获取学校列表
     *
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @param schoolType 学校类型（可选）
     * @param schoolCity 学校所在城市（可选）
     * @param keyword 关键词（可选）
     * @return 分页结果
     */
    @GetMapping("/page")
    public Result<Map<String, Object>> getSchoolsWithPagination(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String schoolType,
            @RequestParam(required = false) String schoolCity,
            @RequestParam(required = false) String keyword) {
        
        try {
            // 参数验证
            if (page < 1) page = 1;
            if (size < 1 || size > 100) size = 20;
            
            List<RkSchool> schools;
            Long total;
            
            // 根据条件查询
            if (StringUtils.hasText(schoolType) || StringUtils.hasText(schoolCity) || StringUtils.hasText(keyword)) {
                schools = rkSchoolService.getSchoolsByCondition(schoolType, schoolCity, keyword, page, size);
                total = rkSchoolService.getSchoolCountByCondition(schoolType, schoolCity, keyword);
            } else {
                schools = rkSchoolService.getSchoolsWithPagination(page, size);
                total = rkSchoolService.getTotalSchoolCount();
            }
            
            Map<String, Object> result = new HashMap<>();
            result.put("schools", schools);
            result.put("total", total);
            result.put("page", page);
            result.put("size", size);
            result.put("totalPages", (total + size - 1) / size);
            
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("获取学校列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据学校类型获取学校列表
     *
     * @param schoolType 学校类型
     * @return 学校列表
     */
    @GetMapping("/type/{schoolType}")
    public Result<List<RkSchool>> getSchoolsByType(@PathVariable String schoolType) {
        if (!StringUtils.hasText(schoolType)) {
            return Result.error("学校类型不能为空");
        }
        
        try {
            List<RkSchool> schools = rkSchoolService.getSchoolsByType(schoolType);
            return Result.success(schools);
        } catch (Exception e) {
            return Result.error("获取学校列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据学校所在城市获取学校列表
     *
     * @param schoolCity 学校所在城市
     * @return 学校列表
     */
    @GetMapping("/city/{schoolCity}")
    public Result<List<RkSchool>> getSchoolsByCity(@PathVariable String schoolCity) {
        if (!StringUtils.hasText(schoolCity)) {
            return Result.error("学校城市不能为空");
        }
        
        try {
            List<RkSchool> schools = rkSchoolService.getSchoolsByCity(schoolCity);
            return Result.success(schools);
        } catch (Exception e) {
            return Result.error("获取学校列表失败: " + e.getMessage());
        }
    }

    /**
     * 根据关键词搜索学校
     *
     * @param keyword 关键词
     * @return 学校列表
     */
    @GetMapping("/search")
    public Result<List<RkSchool>> searchSchools(@RequestParam String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return Result.error("搜索关键词不能为空");
        }
        
        try {
            List<RkSchool> schools = rkSchoolService.searchSchools(keyword);
            return Result.success(schools);
        } catch (Exception e) {
            return Result.error("搜索学校失败: " + e.getMessage());
        }
    }



    /**
     * 获取所有学校类型
     *
     * @return 学校类型列表
     */
    @GetMapping("/types")
    public Result<List<String>> getAllSchoolTypes() {
        try {
            List<String> types = rkSchoolService.getAllSchoolTypes();
            return Result.success(types);
        } catch (Exception e) {
            return Result.error("获取学校类型失败: " + e.getMessage());
        }
    }

    /**
     * 获取所有学校城市
     *
     * @return 学校城市列表
     */
    @GetMapping("/cities")
    public Result<List<String>> getAllSchoolCities() {
        try {
            List<String> cities = rkSchoolService.getAllSchoolCities();
            return Result.success(cities);
        } catch (Exception e) {
            return Result.error("获取学校城市失败: " + e.getMessage());
        }
    }

    /**
     * 获取学校统计信息
     *
     * @return 统计信息
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getSchoolStats() {
        try {
            Map<String, Object> stats = new HashMap<>();
            
            // 获取学校总数
            Long totalSchools = rkSchoolService.getTotalSchoolCount();
            stats.put("totalSchools", totalSchools);
            
            // 获取学校类型统计
            List<String> types = rkSchoolService.getAllSchoolTypes();
            stats.put("totalTypes", types.size());
            stats.put("types", types);
            
            // 获取学校城市统计
            List<String> cities = rkSchoolService.getAllSchoolCities();
            stats.put("totalCities", cities.size());
            stats.put("cities", cities);
            
            return Result.success(stats);
        } catch (Exception e) {
            return Result.error("获取统计信息失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取学校历年排名
     *
     * @param schoolId 学校ID
     * @return 历年排名列表
     */
    @GetMapping("/{schoolId}/ranks")
    public Result<List<RkSchoolRank>> getSchoolRanks(@PathVariable Integer schoolId) {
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
     * 获取学校优势学科
     *
     * @param schoolId 学校ID
     * @return 优势学科列表
     */
    @GetMapping("/{schoolId}/subjects")
    public Result<List<RkSubjectRank>> getSchoolSubjects(@PathVariable Integer schoolId) {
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
     * 获取学校相关课程
     *
     * @param schoolId 学校ID
     * @return 课程列表
     */
    @GetMapping("/{schoolId}/courses")
    public Result<List<Course>> getSchoolCourses(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        
        try {
            // 先根据学校ID获取学校信息
            RkSchool school = rkSchoolService.getSchoolById(schoolId);
            if (school == null) {
                return Result.error("学校不存在");
            }
            
            // 使用学校中文名查询课程（带关联信息）
            List<Course> courses = courseService.getCoursesBySchoolNameWithDetails(school.getSchoolCn());
            return Result.success(courses);
        } catch (Exception e) {
            return Result.error("获取学校课程失败: " + e.getMessage());
        }
    }
}
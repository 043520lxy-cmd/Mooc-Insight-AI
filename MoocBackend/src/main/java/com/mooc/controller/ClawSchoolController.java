package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.RkMajorRank;
import com.mooc.entity.RkSatisfactionItem;
import com.mooc.entity.RkSchool;
import com.mooc.entity.RkSchoolRank;
import com.mooc.entity.RkSubjectRank;
import com.mooc.service.RkMajorRankService;
import com.mooc.service.RkSatisfactionItemService;
import com.mooc.service.RkSchoolRankService;
import com.mooc.service.RkSchoolService;
import com.mooc.service.RkSubjectRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/Claw")
public class ClawSchoolController {

    @Autowired
    private RkSchoolService rkSchoolService;
    @Autowired
    private RkSchoolRankService rkSchoolRankService;
    @Autowired
    private RkSubjectRankService rkSubjectRankService;
    @Autowired
    private RkMajorRankService rkMajorRankService;
    @Autowired
    private RkSatisfactionItemService rkSatisfactionItemService;

    @GetMapping("/schools/page")
    public Result<Map<String, Object>> ClawListSchools(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String keyword
    ) {
        try {
            if (page < 1) page = 1;
            if (size < 1 || size > 100) size = 20;

            List<RkSchool> schools;
            Long total;
            if (StringUtils.hasText(type) || StringUtils.hasText(city) || StringUtils.hasText(keyword)) {
                schools = rkSchoolService.getSchoolsByCondition(type, city, keyword, page, size);
                total = rkSchoolService.getSchoolCountByCondition(type, city, keyword);
            } else {
                schools = rkSchoolService.getSchoolsWithPagination(page, size);
                total = rkSchoolService.getTotalSchoolCount();
            }

            Map<String, Object> data = new HashMap<>();
            data.put("schools", schools);
            data.put("total", total);
            data.put("page", page);
            data.put("size", size);
            data.put("totalPages", (total + size - 1) / size);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("ClawListSchools失败: " + e.getMessage());
        }
    }

    @GetMapping("/schools/{schoolId}/profile")
    public Result<Map<String, Object>> ClawGetSchoolProfile(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        try {
            RkSchool school = rkSchoolService.getSchoolById(schoolId);
            if (school == null) {
                return Result.error("学校不存在");
            }

            List<RkSchoolRank> ranks = rkSchoolRankService.getSchoolRanksBySchoolId(schoolId);
            List<RkSubjectRank> subjects = rkSubjectRankService.getSubjectRanksBySchoolId(schoolId);
            List<RkMajorRank> majors = rkMajorRankService.getMajorRanksBySchoolId(schoolId);
            List<RkSatisfactionItem> satisfaction = rkSatisfactionItemService.getSatisfactionItemsBySchoolId(schoolId);

            Map<String, Object> meta = new HashMap<>();
            meta.put("latestRank", rkSchoolRankService.getLatestSchoolRankBySchoolId(schoolId));
            meta.put("aPlusSubjects", rkSubjectRankService.getAPlusSubjectCountBySchoolId(schoolId));
            meta.put("aPlusMajors", rkMajorRankService.countAPlusMajorsBySchoolId(schoolId));
            meta.put("avgSatisfaction", rkSatisfactionItemService.getAverageSatisfactionBySchoolId(schoolId));

            Map<String, Object> data = new HashMap<>();
            data.put("school", school);
            data.put("ranks", ranks);
            data.put("subjects", subjects);
            data.put("majors", majors);
            data.put("satisfaction", satisfaction);
            data.put("meta", meta);

            return Result.success(data);
        } catch (Exception e) {
            return Result.error("ClawGetSchoolProfile失败: " + e.getMessage());
        }
    }

    @GetMapping("/schools/{schoolId}/subjects")
    public Result<List<RkSubjectRank>> ClawGetSchoolSubjects(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        try {
            return Result.success(rkSubjectRankService.getSubjectRanksBySchoolId(schoolId));
        } catch (Exception e) {
            return Result.error("ClawGetSchoolSubjects失败: " + e.getMessage());
        }
    }

    @GetMapping("/schools/{schoolId}/majors")
    public Result<Map<String, Object>> ClawGetSchoolMajors(
            @PathVariable Integer schoolId,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer top
    ) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        try {
            if (top != null && top > 0) {
                Map<String, Object> res = new HashMap<>();
                res.put("majors", rkMajorRankService.getTopMajorRanksBySchoolId(schoolId, top));
                return Result.success(res);
            }
            return Result.success(rkMajorRankService.getMajorRanksWithPagination(schoolId, page, size));
        } catch (Exception e) {
            return Result.error("ClawGetSchoolMajors失败: " + e.getMessage());
        }
    }

    @GetMapping("/schools/{schoolId}/satisfaction")
    public Result<List<RkSatisfactionItem>> ClawGetSchoolSatisfaction(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        try {
            return Result.success(rkSatisfactionItemService.getSatisfactionItemsBySchoolId(schoolId));
        } catch (Exception e) {
            return Result.error("ClawGetSchoolSatisfaction失败: " + e.getMessage());
        }
    }

    @GetMapping("/schools/{schoolId}/ranks")
    public Result<List<RkSchoolRank>> ClawGetSchoolRanks(@PathVariable Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            return Result.error("学校ID不能为空或无效");
        }
        try {
            return Result.success(rkSchoolRankService.getSchoolRanksBySchoolId(schoolId));
        } catch (Exception e) {
            return Result.error("ClawGetSchoolRanks失败: " + e.getMessage());
        }
    }

    @GetMapping("/meta")
    public Result<Map<String, Object>> ClawGetMeta() {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("schoolTypes", rkSchoolService.getAllSchoolTypes());
            data.put("schoolCities", rkSchoolService.getAllSchoolCities());
            data.put("subjectNames", rkSubjectRankService.getAllSubjectNames());
            data.put("subjectLevels", rkSubjectRankService.getAllSubjectLevels());
            data.put("satisfactionItems", rkSatisfactionItemService.getAllItemNames());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("ClawGetMeta失败: " + e.getMessage());
        }
    }
}


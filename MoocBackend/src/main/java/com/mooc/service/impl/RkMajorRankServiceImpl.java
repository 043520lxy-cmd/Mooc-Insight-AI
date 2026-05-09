package com.mooc.service.impl;

import com.mooc.entity.RkMajorRank;
import com.mooc.mapper.RkMajorRankMapper;
import com.mooc.service.RkMajorRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 专业排名服务实现类
 */
@Service
public class RkMajorRankServiceImpl implements RkMajorRankService {
    
    @Autowired
    private RkMajorRankMapper rkMajorRankMapper;
    
    @Override
    public List<RkMajorRank> getAllMajorRanks() {
        return rkMajorRankMapper.findAll();
    }
    
    @Override
    public List<RkMajorRank> getMajorRanksBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkMajorRankMapper.findBySchoolId(schoolId);
    }
    
    @Override
    public List<RkMajorRank> getTopMajorRanksBySchoolId(Integer schoolId, int limit) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        if (limit < 1) {
            limit = 10;
        }
        return rkMajorRankMapper.findTopMajorsBySchoolId(schoolId, limit);
    }
    
    @Override
    public Long countAPlusMajorsBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkMajorRankMapper.countAPlusMajorsBySchoolId(schoolId);
    }
    
    @Override
    public List<Map<String, Object>> getMajorLevelStatsBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkMajorRankMapper.getMajorLevelStatsBySchoolId(schoolId);
    }
    
    @Override
    public Map<String, Object> getMajorRanksWithPagination(Integer schoolId, Integer page, Integer size) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        
        // 获取所有专业排名数据
        List<RkMajorRank> allMajorRanks = rkMajorRankMapper.findBySchoolId(schoolId);
        
        // 计算分页
        int total = allMajorRanks.size();
        int startIndex = (page - 1) * size;
        int endIndex = Math.min(startIndex + size, total);
        
        List<RkMajorRank> pagedMajorRanks = new ArrayList<>();
        if (startIndex < total) {
            pagedMajorRanks = allMajorRanks.subList(startIndex, endIndex);
        }
        
        // 构建返回数据
        Map<String, Object> result = new HashMap<>();
        result.put("majors", pagedMajorRanks);
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);
        
        return result;
    }
}
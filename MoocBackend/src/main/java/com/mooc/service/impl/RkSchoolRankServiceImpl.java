package com.mooc.service.impl;

import com.mooc.entity.RkSchoolRank;
import com.mooc.mapper.RkSchoolRankMapper;
import com.mooc.service.RkSchoolRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 学校历年排名服务实现类
 */
@Service
public class RkSchoolRankServiceImpl implements RkSchoolRankService {
    
    @Autowired
    private RkSchoolRankMapper rkSchoolRankMapper;
    
    @Override
    public List<RkSchoolRank> getSchoolRanksBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkSchoolRankMapper.findBySchoolId(schoolId);
    }
    
    @Override
    public RkSchoolRank getSchoolRankBySchoolIdAndYear(Integer schoolId, Integer year) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        if (year == null || year <= 0) {
            throw new IllegalArgumentException("年份不能为空或无效");
        }
        return rkSchoolRankMapper.findBySchoolIdAndYear(schoolId, year);
    }
    
    @Override
    public List<RkSchoolRank> getSchoolRanksByYear(Integer year) {
        if (year == null || year <= 0) {
            throw new IllegalArgumentException("年份不能为空或无效");
        }
        return rkSchoolRankMapper.findByYear(year);
    }
    
    @Override
    public List<RkSchoolRank> getAllSchoolRanks() {
        return rkSchoolRankMapper.findAll();
    }
    
    @Override
    public RkSchoolRank getLatestSchoolRankBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkSchoolRankMapper.findLatestBySchoolId(schoolId);
    }
}
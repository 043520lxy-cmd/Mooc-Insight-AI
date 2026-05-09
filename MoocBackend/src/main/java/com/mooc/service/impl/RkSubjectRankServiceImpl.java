package com.mooc.service.impl;

import com.mooc.entity.RkSubjectRank;
import com.mooc.mapper.RkSubjectRankMapper;
import com.mooc.service.RkSubjectRankService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 优势学科服务实现类
 */
@Service
public class RkSubjectRankServiceImpl implements RkSubjectRankService {
    
    @Autowired
    private RkSubjectRankMapper rkSubjectRankMapper;
    
    @Override
    public List<RkSubjectRank> getSubjectRanksBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkSubjectRankMapper.findBySchoolId(schoolId);
    }
    
    @Override
    public RkSubjectRank getSubjectRankBySchoolIdAndSubjectName(Integer schoolId, String subjectName) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        if (!StringUtils.hasText(subjectName)) {
            throw new IllegalArgumentException("学科名称不能为空");
        }
        return rkSubjectRankMapper.findBySchoolIdAndSubjectName(schoolId, subjectName);
    }
    
    @Override
    public List<RkSubjectRank> getSubjectRanksBySubjectName(String subjectName) {
        if (!StringUtils.hasText(subjectName)) {
            throw new IllegalArgumentException("学科名称不能为空");
        }
        return rkSubjectRankMapper.findBySubjectName(subjectName);
    }
    
    @Override
    public List<RkSubjectRank> getSubjectRanksBySubjectLevel(String subjectLevel) {
        if (!StringUtils.hasText(subjectLevel)) {
            throw new IllegalArgumentException("学科等级不能为空");
        }
        return rkSubjectRankMapper.findBySubjectLevel(subjectLevel);
    }
    
    @Override
    public List<RkSubjectRank> getAllSubjectRanks() {
        return rkSubjectRankMapper.findAll();
    }
    
    @Override
    public Integer getAPlusSubjectCountBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        Integer count = rkSubjectRankMapper.countAPlusSubjectsBySchoolId(schoolId);
        return count != null ? count : 0;
    }
    
    @Override
    public List<String> getAllSubjectNames() {
        return rkSubjectRankMapper.findAllSubjectNames();
    }
    
    @Override
    public List<String> getAllSubjectLevels() {
        return rkSubjectRankMapper.findAllSubjectLevels();
    }
}
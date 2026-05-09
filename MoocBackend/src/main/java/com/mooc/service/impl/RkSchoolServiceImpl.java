package com.mooc.service.impl;

import com.mooc.entity.RkSchool;
import com.mooc.mapper.RkSchoolMapper;
import com.mooc.service.RkSchoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 学校排名服务实现类
 */
@Service
public class RkSchoolServiceImpl implements RkSchoolService {

    @Autowired
    private RkSchoolMapper rkSchoolMapper;

    @Override
    public List<RkSchool> getAllSchools() {
        return rkSchoolMapper.findAll();
    }

    @Override
    public RkSchool getSchoolById(Integer id) {
        if (id == null) {
            return null;
        }
        return rkSchoolMapper.findById(id);
    }

    @Override
    public RkSchool getSchoolByName(String schoolCn) {
        if (!StringUtils.hasText(schoolCn)) {
            return null;
        }
        return rkSchoolMapper.findBySchoolCn(schoolCn);
    }

    @Override
    public List<RkSchool> getSchoolsByType(String schoolType) {
        if (!StringUtils.hasText(schoolType)) {
            return getAllSchools();
        }
        return rkSchoolMapper.findBySchoolType(schoolType);
    }

    @Override
    public List<RkSchool> getSchoolsByCity(String schoolCity) {
        if (!StringUtils.hasText(schoolCity)) {
            return getAllSchools();
        }
        return rkSchoolMapper.findBySchoolCity(schoolCity);
    }

    @Override
    public List<RkSchool> searchSchools(String keyword) {
        if (!StringUtils.hasText(keyword)) {
            return getAllSchools();
        }
        return rkSchoolMapper.findByKeyword(keyword);
    }

    @Override
    public List<RkSchool> getSchoolsWithPagination(int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return rkSchoolMapper.findWithPagination(offset, size);
    }

    @Override
    public List<RkSchool> getSchoolsByCondition(String schoolType, String schoolCity, String keyword, int page, int size) {
        if (page < 1) page = 1;
        if (size < 1) size = 10;
        
        int offset = (page - 1) * size;
        return rkSchoolMapper.findByCondition(schoolType, schoolCity, keyword, offset, size);
    }

    @Override
    public Long getTotalSchoolCount() {
        return rkSchoolMapper.countAll();
    }

    @Override
    public Long getSchoolCountByCondition(String schoolType, String schoolCity, String keyword) {
        return rkSchoolMapper.countByCondition(schoolType, schoolCity, keyword);
    }



    @Override
    public List<String> getAllSchoolTypes() {
        return getAllSchools().stream()
                .map(RkSchool::getSchoolType)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    @Override
    public List<String> getAllSchoolCities() {
        return getAllSchools().stream()
                .map(RkSchool::getSchoolCity)
                .filter(StringUtils::hasText)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }
}
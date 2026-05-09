package com.mooc.service.impl;

import com.mooc.entity.RkSatisfactionItem;
import com.mooc.mapper.RkSatisfactionItemMapper;
import com.mooc.service.RkSatisfactionItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 学生满意度服务实现类
 */
@Service
public class RkSatisfactionItemServiceImpl implements RkSatisfactionItemService {
    
    @Autowired
    private RkSatisfactionItemMapper rkSatisfactionItemMapper;
    
    @Override
    public List<RkSatisfactionItem> getSatisfactionItemsBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        return rkSatisfactionItemMapper.findBySchoolId(schoolId);
    }
    
    @Override
    public RkSatisfactionItem getSatisfactionItemBySchoolIdAndItemName(Integer schoolId, String itemName) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        if (!StringUtils.hasText(itemName)) {
            throw new IllegalArgumentException("项目名称不能为空");
        }
        return rkSatisfactionItemMapper.findBySchoolIdAndItemName(schoolId, itemName);
    }
    
    @Override
    public List<RkSatisfactionItem> getSatisfactionItemsByItemName(String itemName) {
        if (!StringUtils.hasText(itemName)) {
            throw new IllegalArgumentException("项目名称不能为空");
        }
        return rkSatisfactionItemMapper.findByItemName(itemName);
    }
    
    @Override
    public List<RkSatisfactionItem> getAllSatisfactionItems() {
        return rkSatisfactionItemMapper.findAll();
    }
    
    @Override
    public Double getAverageSatisfactionBySchoolId(Integer schoolId) {
        if (schoolId == null || schoolId <= 0) {
            throw new IllegalArgumentException("学校ID不能为空或无效");
        }
        Double average = rkSatisfactionItemMapper.findAverageSatisfactionBySchoolId(schoolId);
        return average != null ? average : 0.0;
    }
    
    @Override
    public List<String> getAllItemNames() {
        return rkSatisfactionItemMapper.findAllItemNames();
    }
}
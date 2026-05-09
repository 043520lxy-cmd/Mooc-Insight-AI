package com.mooc.service.impl;

import com.mooc.entity.Category;
import com.mooc.mapper.CategoryMapper;
import com.mooc.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;
    
    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.findAll();
    }
    
    @Override
    public Category getCategoryById(Integer id) {
        return categoryMapper.findById(id);
    }
    
    @Override
    public Optional<Category> getCategoryByName(String category) {
        Category result = categoryMapper.findByCategory(category);
        return Optional.ofNullable(result);
    }
    
    @Override
    public Category saveCategory(Category category) {
        if (category.getId() == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.update(category);
        }
        return category;
    }
}
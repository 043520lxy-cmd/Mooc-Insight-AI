package com.mooc.service;

import com.mooc.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    
    List<Category> getAllCategories();
    
    Category getCategoryById(Integer id);
    
    Optional<Category> getCategoryByName(String category);
    
    Category saveCategory(Category category);
}
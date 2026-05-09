package com.mooc.mapper;

import com.mooc.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CategoryMapper {
    
    List<Category> findAll();
    
    Category findById(@Param("id") Integer id);
    
    Category findByCategory(@Param("category") String category);
    
    int insert(Category category);
    
    int update(Category category);
    
    int deleteById(@Param("id") Integer id);
}
package com.mooc.mapper;

import com.mooc.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {
    
    /**
     * 查询所有用户
     */
    List<User> findAll();
    
    /**
     * 根据用户ID查询用户
     */
    User findById(@Param("userId") Integer userId);
    
    /**
     * 根据用户账号查询用户
     */
    User findByAccount(@Param("userAccount") String userAccount);
    
    /**
     * 根据邮箱查询用户
     */
    User findByEmail(@Param("userEmail") String userEmail);
    
    /**
     * 插入新用户
     */
    int insert(User user);
    
    /**
     * 更新用户信息
     */
    int update(User user);
    
    /**
     * 根据用户ID删除用户
     */
    int deleteById(@Param("userId") Integer userId);
    
    /**
     * 根据角色查询用户列表
     */
    List<User> findByRole(@Param("userRole") Integer userRole);
    
    /**
     * 根据状态查询用户列表
     */
    List<User> findByStatus(@Param("userStatus") Integer userStatus);
}
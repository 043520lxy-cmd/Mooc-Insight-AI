package com.mooc.service;

import com.mooc.entity.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    /**
     * 用户登录
     *
     * @param userAccount 用户账号
     * @param password 密码
     * @return 登录成功返回用户信息，失败返回null
     */
    User login(String userAccount, String password);
    
    /**
     * 用户注册
     *
     * @param user 用户信息
     * @return 注册成功返回用户信息，失败返回null
     */
    User register(User user);
    
    /**
     * 根据用户ID获取用户信息
     *
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserById(Integer userId);
    
    /**
     * 根据用户账号获取用户信息
     *
     * @param userAccount 用户账号
     * @return 用户信息
     */
    User getUserByAccount(String userAccount);
    
    /**
     * 更新用户信息
     *
     * @param user 用户信息
     * @return 更新成功返回true，失败返回false
     */
    boolean updateUser(User user);
    
    /**
     * 修改密码
     *
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 修改成功返回true，失败返回false
     */
    boolean changePassword(Integer userId, String oldPassword, String newPassword);
    
    /**
     * 获取所有用户列表（管理员功能）
     *
     * @return 用户列表
     */
    List<User> getAllUsers();
    
    /**
     * 根据角色获取用户列表
     *
     * @param userRole 用户角色
     * @return 用户列表
     */
    List<User> getUsersByRole(Integer userRole);
    
    /**
     * 删除用户（管理员功能）
     *
     * @param userId 用户ID
     * @return 删除成功返回true，失败返回false
     */
    boolean deleteUser(Integer userId);
    
    /**
     * 更新用户状态（管理员功能）
     *
     * @param userId 用户ID
     * @param status 用户状态
     * @return 更新成功返回true，失败返回false
     */
    boolean updateUserStatus(Integer userId, Integer status);
    
    /**
     * 检查用户账号是否已存在
     *
     * @param userAccount 用户账号
     * @return 存在返回true，不存在返回false
     */
    boolean isAccountExists(String userAccount);
    
    /**
     * 检查邮箱是否已存在
     *
     * @param userEmail 用户邮箱
     * @return 存在返回true，不存在返回false
     */
    boolean isEmailExists(String userEmail);
}
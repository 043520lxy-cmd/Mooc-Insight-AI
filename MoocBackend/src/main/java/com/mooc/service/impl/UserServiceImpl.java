package com.mooc.service.impl;

import com.mooc.entity.User;
import com.mooc.mapper.UserMapper;
import com.mooc.service.UserService;
import com.mooc.utils.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User login(String userAccount, String password) {
        if (!StringUtils.hasText(userAccount) || !StringUtils.hasText(password)) {
            return null;
        }
        
        // 根据账号查询用户
        User user = userMapper.findByAccount(userAccount);
        if (user == null) {
            return null;
        }
        
        // 检查用户状态
        if (user.getUserStatus() != 0) {
            return null; // 用户被禁用
        }
        
        // 验证密码
        if (PasswordUtil.verifyPasswordWithInfo(password, user.getUserPwd())) {
            // 密码正确，清除密码信息后返回
            user.setUserPwd(null);
            return user;
        }
        
        return null;
    }

    @Override
    public User register(User user) {
        if (user == null || !StringUtils.hasText(user.getUserAccount()) || 
            !StringUtils.hasText(user.getUserName()) || !StringUtils.hasText(user.getUserPwd())) {
            return null;
        }
        
        // 检查账号是否已存在
        if (isAccountExists(user.getUserAccount())) {
            return null;
        }
        
        // 检查邮箱是否已存在（如果提供了邮箱）
        if (StringUtils.hasText(user.getUserEmail()) && isEmailExists(user.getUserEmail())) {
            return null;
        }
        
        // 加密密码
        String passwordInfo = PasswordUtil.generatePasswordInfo(user.getUserPwd());
        user.setUserPwd(passwordInfo);
        
        // 设置默认值
        if (user.getUserRole() == null) {
            user.setUserRole(1); // 默认为普通用户
        }
        if (user.getUserStatus() == null) {
            user.setUserStatus(0); // 默认可用
        }
        if (!StringUtils.hasText(user.getUserAvatar())) {
            user.setUserAvatar("/images/avat.jpg"); // 设置默认头像
        }
        
        // 插入用户
        int result = userMapper.insert(user);
        if (result > 0) {
            // 清除密码信息后返回
            user.setUserPwd(null);
            return user;
        }
        
        return null;
    }

    @Override
    public User getUserById(Integer userId) {
        if (userId == null) {
            return null;
        }
        
        User user = userMapper.findById(userId);
        if (user != null) {
            user.setUserPwd(null); // 清除密码信息
        }
        return user;
    }

    @Override
    public User getUserByAccount(String userAccount) {
        if (!StringUtils.hasText(userAccount)) {
            return null;
        }
        
        User user = userMapper.findByAccount(userAccount);
        if (user != null) {
            user.setUserPwd(null); // 清除密码信息
        }
        return user;
    }

    @Override
    public boolean updateUser(User user) {
        if (user == null || user.getUserId() == null) {
            return false;
        }
        
        // 如果要更新密码，需要加密
        if (StringUtils.hasText(user.getUserPwd())) {
            String passwordInfo = PasswordUtil.generatePasswordInfo(user.getUserPwd());
            user.setUserPwd(passwordInfo);
        }
        
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean changePassword(Integer userId, String oldPassword, String newPassword) {
        if (userId == null || !StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return false;
        }
        
        // 获取用户信息（包含密码）
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        // 验证旧密码
        if (!PasswordUtil.verifyPasswordWithInfo(oldPassword, user.getUserPwd())) {
            return false;
        }
        
        // 加密新密码
        String newPasswordInfo = PasswordUtil.generatePasswordInfo(newPassword);
        user.setUserPwd(newPasswordInfo);
        
        return userMapper.update(user) > 0;
    }

    @Override
    public List<User> getAllUsers() {
        List<User> users = userMapper.findAll();
        // 清除所有用户的密码信息
        users.forEach(user -> user.setUserPwd(null));
        return users;
    }

    @Override
    public List<User> getUsersByRole(Integer userRole) {
        if (userRole == null) {
            return null;
        }
        
        List<User> users = userMapper.findByRole(userRole);
        // 清除所有用户的密码信息
        users.forEach(user -> user.setUserPwd(null));
        return users;
    }

    @Override
    public boolean deleteUser(Integer userId) {
        if (userId == null) {
            return false;
        }
        
        return userMapper.deleteById(userId) > 0;
    }

    @Override
    public boolean updateUserStatus(Integer userId, Integer status) {
        if (userId == null || status == null) {
            return false;
        }
        
        User user = userMapper.findById(userId);
        if (user == null) {
            return false;
        }
        
        user.setUserStatus(status);
        return userMapper.update(user) > 0;
    }

    @Override
    public boolean isAccountExists(String userAccount) {
        if (!StringUtils.hasText(userAccount)) {
            return false;
        }
        
        return userMapper.findByAccount(userAccount) != null;
    }

    @Override
    public boolean isEmailExists(String userEmail) {
        if (!StringUtils.hasText(userEmail)) {
            return false;
        }
        
        return userMapper.findByEmail(userEmail) != null;
    }
}
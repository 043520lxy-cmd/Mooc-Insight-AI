package com.mooc.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 用户实体类
 */
@Data
public class User {

    private Integer userId;
    private String userAccount;
    private String userName;
    private String userPwd;
    private String userAvatar;
    private String userEmail;
    private Integer userRole; // 0：管理员，1：普通用户，2：游客
    private Integer userStatus; // 0：可用，1：不可用
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
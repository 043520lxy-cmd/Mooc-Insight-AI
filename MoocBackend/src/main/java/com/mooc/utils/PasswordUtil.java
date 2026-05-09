package com.mooc.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 密码加密工具类
 * 使用MD5+盐值进行密码加密
 */
public class PasswordUtil {

    /**
     * 生成随机盐值
     *
     * @return Base64编码的盐值
     */
    public static String generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * 使用MD5+盐值加密密码
     *
     * @param password 原始密码
     * @param salt 盐值
     * @return 加密后的密码
     */
    public static String encryptPassword(String password, String salt) {
        try {
            // 将密码和盐值组合
            String saltedPassword = password + salt;
            
            // 使用MD5进行加密
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hashBytes = md.digest(saltedPassword.getBytes());
            
            // 转换为十六进制字符串
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5算法不可用", e);
        }
    }

    /**
     * 验证密码是否正确
     *
     * @param inputPassword 用户输入的密码
     * @param salt 存储的盐值
     * @param storedPassword 存储的加密密码
     * @return true表示密码正确，false表示密码错误
     */
    public static boolean verifyPassword(String inputPassword, String salt, String storedPassword) {
        String encryptedInput = encryptPassword(inputPassword, salt);
        return encryptedInput.equals(storedPassword);
    }

    /**
     * 生成完整的密码信息（包含盐值和加密密码）
     *
     * @param password 原始密码
     * @return 格式为"盐值:加密密码"的字符串
     */
    public static String generatePasswordInfo(String password) {
        String salt = generateSalt();
        String encryptedPassword = encryptPassword(password, salt);
        return salt + ":" + encryptedPassword;
    }

    /**
     * 从完整密码信息中提取盐值
     *
     * @param passwordInfo 格式为"盐值:加密密码"的字符串
     * @return 盐值
     */
    public static String extractSalt(String passwordInfo) {
        if (passwordInfo != null && passwordInfo.contains(":")) {
            return passwordInfo.split(":")[0];
        }
        return null;
    }

    /**
     * 从完整密码信息中提取加密密码
     *
     * @param passwordInfo 格式为"盐值:加密密码"的字符串
     * @return 加密密码
     */
    public static String extractEncryptedPassword(String passwordInfo) {
        if (passwordInfo != null && passwordInfo.contains(":")) {
            return passwordInfo.split(":")[1];
        }
        return null;
    }

    /**
     * 验证密码（使用完整密码信息）
     *
     * @param inputPassword 用户输入的密码
     * @param passwordInfo 存储的完整密码信息
     * @return true表示密码正确，false表示密码错误
     */
    public static boolean verifyPasswordWithInfo(String inputPassword, String passwordInfo) {
        String salt = extractSalt(passwordInfo);
        String storedPassword = extractEncryptedPassword(passwordInfo);
        
        if (salt == null || storedPassword == null) {
            return false;
        }
        
        return verifyPassword(inputPassword, salt, storedPassword);
    }
}
package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.User;
import com.mooc.service.ImageService;
import com.mooc.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    @Autowired
    private ImageService imageService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 上传头像
     * @param file 上传的文件
     * @param request HTTP请求
     * @return 上传结果
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> uploadAvatar(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
        try {
            // 获取用户ID
            Integer userId = (Integer) request.getAttribute("userId");
            if (userId == null) {
                return Result.error("用户未登录");
            }
            
            // 验证文件
            if (file.isEmpty()) {
                return Result.error("请选择要上传的文件");
            }
            
            // 验证文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("只能上传图片文件");
            }
            
            // 验证文件大小（2MB）
            if (file.getSize() > 2 * 1024 * 1024) {
                return Result.error("文件大小不能超过2MB");
            }
            
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = "jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
            }
            
            // 生成新文件名
            String fileName = "user_" + userId + "_" + UUID.randomUUID().toString().substring(0, 8) + "." + extension;
            
            // 保存文件
            String baseDir = System.getProperty("user.dir");
            String imagesDir = Paths.get(baseDir, "images").toString();
            File uploadDir = new File(imagesDir);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            File destFile = new File(uploadDir, fileName);
            file.transferTo(destFile);
            
            // 构建头像URL
            String avatarUrl = "/images/" + fileName;
            
            // 更新用户头像
            User user = new User();
            user.setUserId(userId);
            user.setUserAvatar(avatarUrl);
            boolean updateSuccess = userService.updateUser(user);
            
            if (updateSuccess) {
                Map<String, String> result = new HashMap<>();
                result.put("url", avatarUrl);
                return Result.success(result);
            } else {
                // 删除已上传的文件
                destFile.delete();
                return Result.error("更新用户头像失败");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
    
    /**
     * 获取课程图片
     * @param courseId 课程ID
     * @return 图片响应
     */
    @GetMapping("/course/{courseId}")
    public ResponseEntity<?> getCourseImage(@PathVariable Integer courseId) {
        String imagePath = imageService.getCourseImagePath(courseId);
        
        if (imagePath == null) {
            // 移除日志
            // System.out.println("未找到课程 " + courseId + " 的图片");
            return ResponseEntity.notFound().build();
        }
        
        try {
            // 获取文件和MIME类型
            File imageFile = new File(imagePath);
            
            if (!imageFile.exists() || !imageFile.isFile()) {
                // 保留错误日志但使用日志级别
                System.err.println("图片文件不存在或不是文件: " + imagePath);
                return ResponseEntity.notFound().build();
            }
            
            String contentType = null;
            try {
                contentType = Files.probeContentType(imageFile.toPath());
            } catch (Exception e) {
                System.err.println("获取内容类型失败: " + e.getMessage());
            }
            
            if (contentType == null) {
                // 根据扩展名判断内容类型
                String fileName = imageFile.getName().toLowerCase();
                if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.endsWith(".webp")) {
                    contentType = "image/webp";
                } else {
                    contentType = "image/jpeg"; // 默认MIME类型
                }
            }
            
            // 返回图片
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(imageFile.length())
                    .body(new FileSystemResource(imageFile));
                    
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("提供图片时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 下载所有课程图片
     * @return 下载结果
     */
    @PostMapping("/download-all")
    public Result<Integer> downloadAllImages() {
        try {
            int count = imageService.downloadAllCourseImages();
            return Result.success(count);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("下载图片失败：" + e.getMessage());
        }
    }
    
    /**
     * 下载指定课程图片
     * @param courseId 课程ID
     * @param imageUrl 图片URL
     * @return 下载结果
     */
    @PostMapping("/download")
    public Result<String> downloadCourseImage(@RequestParam Integer courseId, @RequestParam String imageUrl) {
        try {
            String imagePath = imageService.downloadCourseImage(courseId, imageUrl);
            if (imagePath != null) {
                return Result.success(imagePath);
            } else {
                return Result.error("下载图片失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("下载图片失败：" + e.getMessage());
        }
    }

    /**
     * 获取通用图片（包括默认头像等）
     * @param imageName 图片名称
     * @return 图片响应
     */
    @GetMapping("/{imageName}")
    public ResponseEntity<?> getImage(@PathVariable String imageName) {
        // 通用图片存储在images目录下
        String baseDir = System.getProperty("user.dir");
        String imagePath = Paths.get(baseDir, "images", imageName).toString();
        File imageFile = new File(imagePath);
        
        if (!imageFile.exists() || !imageFile.isFile()) {
            System.err.println("图片不存在: " + imagePath);
            return ResponseEntity.notFound().build();
        }
        
        try {
            // 获取文件和MIME类型
            String contentType = null;
            try {
                contentType = Files.probeContentType(imageFile.toPath());
            } catch (Exception e) {
                System.err.println("获取内容类型失败: " + e.getMessage());
            }
            
            if (contentType == null) {
                // 根据扩展名判断内容类型
                String fileName = imageFile.getName().toLowerCase();
                if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".gif")) {
                    contentType = "image/gif";
                } else if (fileName.endsWith(".webp")) {
                    contentType = "image/webp";
                } else {
                    contentType = "image/jpeg"; // 默认MIME类型
                }
            }
            
            // 返回图片
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(imageFile.length())
                    .body(new FileSystemResource(imageFile));
                    
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("提供图片时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    /**
     * 获取词云图片
     * @param imageName 图片名称
     * @return 图片响应
     */
    @GetMapping("/wordcloud/{imageName}")
    public ResponseEntity<?> getWordcloudImage(@PathVariable String imageName) {
        // 词云图片存储在python/wordcloud_images目录下
        String baseDir = System.getProperty("user.dir");
        String wordcloudDir = Paths.get(baseDir, "python", "wordcloud_images").toString();
        
        String imagePath = Paths.get(wordcloudDir, imageName).toString();
        File imageFile = new File(imagePath);
        
        if (!imageFile.exists() || !imageFile.isFile()) {
            System.err.println("词云图片不存在: " + imagePath);
            return ResponseEntity.notFound().build();
        }
        
        try {
            // 获取文件和MIME类型
            String contentType = null;
            try {
                contentType = Files.probeContentType(imageFile.toPath());
            } catch (Exception e) {
                System.err.println("获取内容类型失败: " + e.getMessage());
            }
            
            if (contentType == null) {
                // 根据扩展名判断内容类型
                String fileName = imageFile.getName().toLowerCase();
                if (fileName.endsWith(".png")) {
                    contentType = "image/png";
                } else if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
                    contentType = "image/jpeg";
                } else {
                    contentType = "image/png"; // 默认词云为PNG格式
                }
            }
            
            // 返回图片
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .contentLength(imageFile.length())
                    .body(new FileSystemResource(imageFile));
                    
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("提供词云图片时发生错误: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
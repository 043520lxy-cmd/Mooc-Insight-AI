package com.mooc.service.impl;

import com.mooc.entity.Course;
import com.mooc.mapper.CourseMapper;
import com.mooc.service.ImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class ImageServiceImpl implements ImageService {
    
    @Autowired
    private CourseMapper courseMapper;
    
    @Value("${mooc.images.path:${user.dir}/images}")
    private String imagesPath;
    
    @PostConstruct
    public void init() {
        // 处理路径，去除可能的多余空格
        imagesPath = imagesPath.trim();
        System.out.println("图片保存路径: " + imagesPath);
        
        // 创建图片目录
        File imagesDir = new File(imagesPath);
        if (!imagesDir.exists()) {
            if (imagesDir.mkdirs()) {
                System.out.println("创建图片目录成功：" + imagesDir.getAbsolutePath());
            } else {
                System.err.println("创建图片目录失败：" + imagesDir.getAbsolutePath());
            }
        }
    }
    
    @Override
    public String downloadCourseImage(Integer courseId, String imageUrl) throws IOException {
        if (imageUrl == null || imageUrl.trim().isEmpty()) {
            return null;
        }
        
        // 处理URL，确保格式正确
        if (!imageUrl.startsWith("http")) {
            imageUrl = "https:" + imageUrl;
        }
        
        // 获取图片扩展名（默认为jpg）
        String extension = "jpg";
        if (imageUrl.contains(".")) {
            String fileName = imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
            if (fileName.contains(".")) {
                extension = fileName.substring(fileName.lastIndexOf('.') + 1);
                // 如果扩展名包含查询参数，则去掉
                if (extension.contains("?")) {
                    extension = extension.substring(0, extension.indexOf('?'));
                }
            }
        }
        
        // 构建本地文件路径，使用File对象确保路径分隔符正确
        String fileName = "course_" + courseId + "." + extension;
        File imageFile = new File(imagesPath, fileName);
        
        // 如果文件已存在，直接返回路径
        if (imageFile.exists()) {
            return imageFile.getAbsolutePath();
        }
        
        System.out.println("正在下载图片：" + imageUrl + " 到 " + imageFile.getAbsolutePath());
        
        try {
            // 创建URL连接
            URL url = new URL(imageUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)");
            connection.setRequestProperty("Referer", "");
            
            // 检查响应
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.err.println("下载图片失败，状态码：" + responseCode + "，URL：" + imageUrl);
                return null;
            }
            
            // 下载图片到本地
            try (InputStream in = connection.getInputStream()) {
                Files.copy(in, imageFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("图片下载成功：" + imageFile.getAbsolutePath());
                return imageFile.getAbsolutePath();
            }
        } catch (Exception e) {
            System.err.println("下载图片失败：" + e.getMessage() + "，URL：" + imageUrl);
            return null;
        }
    }
    
    @Override
    public String getCourseImagePath(Integer courseId) {
        // 查找可能的图片扩展名
        String[] possibleExtensions = {"jpg", "jpeg", "png", "gif", "webp"};
        
        for (String ext : possibleExtensions) {
            String fileName = "course_" + courseId + "." + ext;
            File imageFile = new File(imagesPath.trim(), fileName);
            
            if (imageFile.exists()) {
                return imageFile.getAbsolutePath();
            }
        }
        
        return null;
    }
    
    @Override
    public int downloadAllCourseImages() {
        List<Course> courses = courseMapper.findAll();
        AtomicInteger successCount = new AtomicInteger(0);
        
        courses.parallelStream().forEach(course -> {
            try {
                String imagePath = downloadCourseImage(course.getCourseId(), course.getImageUrl());
                if (imagePath != null) {
                    successCount.incrementAndGet();
                }
            } catch (IOException e) {
                System.err.println("下载课程ID " + course.getCourseId() + " 的图片失败：" + e.getMessage());
            }
        });
        
        return successCount.get();
    }
}
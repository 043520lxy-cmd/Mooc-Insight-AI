package com.mooc.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/proxy")
public class ProxyController {

    /**
     * 图片代理服务，解决跨域问题
     * @param imageUrl 原始图片URL
     * @return 代理后的图片响应
     */
    @GetMapping("/image")
    public ResponseEntity<byte[]> proxyImage(@RequestParam String imageUrl) {
        try {
            // 解码URL
            String decodedUrl = java.net.URLDecoder.decode(imageUrl, StandardCharsets.UTF_8.name());
            
            // 创建URL连接
            URL url = new URL(decodedUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            
            // 设置请求头，模拟浏览器请求
            connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");
            connection.setRequestProperty("Accept", "image/webp,image/apng,image/*,*/*;q=0.8");
            connection.setRequestProperty("Referer", decodedUrl);
            
            // 获取响应码
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                return ResponseEntity.status(responseCode).build();
            }
            
            // 获取图片数据
            byte[] imageData = connection.getInputStream().readAllBytes();
            
            // 根据内容类型设置响应头
            String contentType = connection.getContentType();
            if (contentType == null || contentType.isEmpty()) {
                contentType = "image/jpeg"; // 默认类型
            }
            
            // 返回图片数据
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .body(imageData);
                    
        } catch (IOException e) {
            e.printStackTrace();
            // 发生错误时返回404
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
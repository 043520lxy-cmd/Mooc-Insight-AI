package com.mooc.service;

import java.io.IOException;

public interface ImageService {
    
    /**
     * 下载课程图片并保存到本地
     * @param courseId 课程ID
     * @param imageUrl 图片URL
     * @return 本地图片路径
     */
    String downloadCourseImage(Integer courseId, String imageUrl) throws IOException;
    
    /**
     * 获取课程图片的本地路径
     * @param courseId 课程ID
     * @return 图片本地路径，如果不存在则返回null
     */
    String getCourseImagePath(Integer courseId);
    
    /**
     * 下载所有课程的图片
     * @return 成功下载的图片数量
     */
    int downloadAllCourseImages();
}
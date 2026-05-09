import request from '../utils/request'

// 获取所有课程
export function getAllCourses() {
    return request({
        url: '/course/list',
        method: 'get'
    })
}

// 获取指定ID的课程
export function getCourseById(id) {
    return request({
        url: `/course/${id}`,
        method: 'get'
    })
}

// 获取指定分类的所有课程
export function getCoursesByCategoryId(categoryId) {
    return request({
        url: `/course/category/${categoryId}`,
        method: 'get'
    })
}

// 搜索课程
export function searchCourses(keyword) {
    return request({
        url: '/course/search',
        method: 'get',
        params: { keyword }
    })
}

// 同步课程数据
export function syncCourses() {
    return request({
        url: '/course/sync',
        method: 'post'
    })
}

// 下载所有课程图片
export function downloadAllImages() {
    return request({
        url: '/images/download-all',
        method: 'post'
    })
} 
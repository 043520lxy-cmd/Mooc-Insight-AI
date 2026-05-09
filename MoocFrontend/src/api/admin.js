import request from '../utils/request'

// 获取系统统计数据
export function getSystemStats() {
    return request({
        url: '/admin/stats',
        method: 'get'
    })
}

// 获取所有用户列表
export function getAllUsers(params) {
    return request({
        url: '/admin/users',
        method: 'get',
        params
    })
}

// 更新用户状态
export function updateUserStatus(userId, status) {
    return request({
        url: `/admin/users/${userId}/status`,
        method: 'put',
        data: { status }
    })
}

// 删除用户
export function deleteUser(userId) {
    return request({
        url: `/admin/users/${userId}`,
        method: 'delete'
    })
}

// 同步所有课程数据
export function syncAllCourses() {
    return request({
        url: '/admin/sync-courses',
        method: 'post',
        timeout: 1800000 // 30分钟超时
    })
}

// 同步单门课程评论数据
export function syncCourseComments(courseId) {
    return request({
        url: `/admin/sync-comments/${courseId}`,
        method: 'post',
        timeout: 600000 // 10分钟超时
    })
}

// 生成词云图
export function generateWordcloud(courseId) {
    return request({
        url: `/admin/generate-wordcloud/${courseId}`,
        method: 'post',
        timeout: 300000 // 5分钟超时
    })
}

// 情感分析
export function analyzeSentiment(courseId) {
    return request({
        url: `/admin/analyze-sentiment/${courseId}`,
        method: 'post',
        timeout: 300000 // 5分钟超时
    })
}
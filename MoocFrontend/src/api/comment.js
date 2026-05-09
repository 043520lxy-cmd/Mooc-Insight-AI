import request from '../utils/request'

// 获取指定课程的所有评论
export function getCommentsByCourseId(courseId) {
    return request({
        url: `/comment/course/${courseId}`,
        method: 'get'
    })
}

// 同步评论数据
export function syncComments(courseId) {
    return request({
        url: `/comment/sync/${courseId}`,
        method: 'post',
        timeout: 600000 // 增加到10分钟超时时间
    })
}

// 批量同步所有课程的评论数据
export function syncAllComments() {
    return request({
        url: `/comment/sync-all`,
        method: 'post',
        timeout: 1800000 // 30分钟超时，处理大量评论数据
    })
}

// 检查评论同步状态
export function checkSyncStatus(courseId) {
    return request({
        url: `/comment/sync-status/${courseId}`,
        method: 'get'
    })
}

// 获取评论时间分析数据
export function getCommentTimeAnalysis(courseId) {
    return request({
        url: `/comment/time-analysis/${courseId}`,
        method: 'get'
    })
}

// 触发评论时间分析
export function analyzeCommentTime(courseId) {
    return request({
        url: `/comment/analyze-time/${courseId}`,
        method: 'post',
        timeout: 300000 // 5分钟超时时间
    })
}



// 获取评论词云数据
export function getCommentWordcloud(courseId) {
    return request({
        url: `/comment/wordcloud/${courseId}`,
        method: 'get'
    })
}

// 触发生成评论词云
export function generateWordcloud(courseId) {
    return request({
        url: `/comment/generate-wordcloud/${courseId}`,
        method: 'post',
        timeout: 300000 // 5分钟超时时间
    })
}

// 获取评论情感分析数据
export function getCommentSentimentAnalysis(courseId) {
    return request({
        url: `/comment/sentiment-analysis/${courseId}`,
        method: 'get'
    })
}

// 触发评论情感分析
export function analyzeSentiment(courseId) {
    return request({
        url: `/comment/analyze-sentiment/${courseId}`,
        method: 'post',
        timeout: 300000 // 5分钟超时时间
    })
}
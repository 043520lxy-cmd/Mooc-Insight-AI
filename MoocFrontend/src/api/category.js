import request from '../utils/request'

// 获取所有分类
export function getAllCategories() {
    return request({
        url: '/category/list',
        method: 'get'
    })
}

// 获取指定ID的分类
export function getCategoryById(id) {
    return request({
        url: `/category/${id}`,
        method: 'get'
    })
}
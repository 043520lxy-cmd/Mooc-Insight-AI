import axios from 'axios'
import { ElMessage } from 'element-plus'
import router from '../router'

// 从环境变量获取API基础URL，如果不存在则使用相对路径
const baseURL = '/api'

const service = axios.create({
    baseURL,
    timeout: 600000
})

// 请求拦截器
service.interceptors.request.use(
    config => {
        // 优先从sessionStorage获取token（当前窗口的登录状态）
        let token = sessionStorage.getItem('token')
        
        // 如果sessionStorage中没有token，但localStorage中有，说明是页面刷新
        // 需要检查是否应该恢复登录状态
        if (!token) {
            const localToken = localStorage.getItem('token')
            const localUserInfo = localStorage.getItem('userInfo')
            const windowId = sessionStorage.getItem('window_id')
            
            // 只有在有窗口ID的情况下才使用localStorage的token
            if (localToken && localUserInfo && windowId) {
                token = localToken
            }
        }
        
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.log('请求错误：', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
service.interceptors.response.use(
    response => {
        const res = response.data

        // 判断接口返回状态
        if (res.code !== 200) {
            ElMessage({
                message: res.message || '服务器错误',
                type: 'error',
                duration: 5 * 1000
            })
            return Promise.reject(new Error(res.message || '未知错误'))
        } else {
            return res
        }
    },
    error => {
        console.log('响应错误：', error)
        
        if (error.response) {
            const { status, data } = error.response
            
            switch (status) {
                case 401:
                    // 未授权，清除token并跳转到登录页
                    // 清除localStorage和sessionStorage中的登录信息
                    localStorage.removeItem('token')
                    localStorage.removeItem('userInfo')
                    sessionStorage.removeItem('token')
                    sessionStorage.removeItem('userInfo')
                    sessionStorage.removeItem('window_id')
                    ElMessage({
                        message: '登录已过期，请重新登录',
                        type: 'error',
                        duration: 5 * 1000
                    })
                    router.push('/login')
                    break
                case 403:
                    ElMessage({
                        message: '权限不足',
                        type: 'error',
                        duration: 5 * 1000
                    })
                    break
                case 404:
                    ElMessage({
                        message: '请求的资源不存在',
                        type: 'error',
                        duration: 5 * 1000
                    })
                    break
                case 500:
                    ElMessage({
                        message: '服务器内部错误',
                        type: 'error',
                        duration: 5 * 1000
                    })
                    break
                default:
                    ElMessage({
                        message: data?.message || error.message || '网络错误',
                        type: 'error',
                        duration: 5 * 1000
                    })
            }
        } else {
            ElMessage({
                message: error.message || '网络错误',
                type: 'error',
                duration: 5 * 1000
            })
        }
        
        return Promise.reject(error)
    }
)

export default service
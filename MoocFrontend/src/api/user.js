import request from '../utils/request'

// 获取用户信息
export const getUserInfo = () => {
  return request.get('/user/profile')
}

// 更新用户信息
export const updateUserInfo = (data) => {
  return request.put('/user/profile', data)
}

// 修改密码
export const changePassword = (data) => {
  return request.put('/user/password', data)
}

// 上传头像
export const uploadAvatar = (file) => {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/user/avatar', formData, {
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

export const aiChat = (data) => {
  return request.post('/user/ai/chat', data)
}

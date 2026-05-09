<template>
  <el-dialog
    v-model="visible"
    title="编辑个人资料"
    width="650px"
    :before-close="handleClose"
    class="edit-profile-dialog"
    append-to-body
    destroy-on-close
    center
    align-center
    :lock-scroll="false"
  >
    <div class="dialog-content">
      <!-- 头像区域 -->
      <div class="avatar-section">
        <div class="avatar-container">
          <el-avatar 
            :size="120" 
            :src="formData.userAvatar ? getAvatarUrl(formData.userAvatar) : undefined"
            class="user-avatar"
          >
            <el-icon><User /></el-icon>
          </el-avatar>
          <div class="avatar-upload">
            <el-upload
              :action="uploadUrl"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleAvatarSuccess"
              :before-upload="beforeAvatarUpload"
              accept="image/*"
            >
              <el-button size="small" type="primary" class="upload-btn">
                <el-icon><Upload /></el-icon>
                更换头像
              </el-button>
            </el-upload>
          </div>
        </div>
      </div>

      <!-- 标签页 -->
      <el-tabs v-model="activeTab" class="profile-tabs">
        <!-- 基本信息 -->
        <el-tab-pane label="基本信息" name="basic">
          <el-form
            ref="formRef"
            :model="formData"
            :rules="rules"
            label-width="100px"
            class="profile-form"
          >
            <el-form-item label="用户昵称" prop="userName">
              <el-input
                v-model="formData.userName"
                placeholder="请输入昵称"
                maxlength="20"
                show-word-limit
                class="form-input"
              >
                <template #prefix>
                  <el-icon><User /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="邮箱地址" prop="userEmail">
              <el-input
                v-model="formData.userEmail"
                placeholder="请输入邮箱地址"
                type="email"
                class="form-input"
              >
                <template #prefix>
                  <el-icon><Message /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            

          </el-form>
        </el-tab-pane>

        <!-- 修改密码 -->
        <el-tab-pane label="修改密码" name="password">
          <el-form
            ref="passwordFormRef"
            :model="passwordData"
            :rules="passwordRules"
            label-width="100px"
            class="password-form"
          >
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input
                v-model="passwordData.oldPassword"
                type="password"
                placeholder="请输入当前密码"
                show-password
                class="form-input"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordData.newPassword"
                type="password"
                placeholder="请输入新密码（6-20位）"
                show-password
                class="form-input"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
            
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordData.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
                class="form-input"
              >
                <template #prefix>
                  <el-icon><Lock /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleClose" class="cancel-btn">取消</el-button>
        <el-button 
          v-if="activeTab === 'basic'"
          type="primary" 
          @click="handleSave" 
          :loading="saving"
          class="save-btn"
        >
          保存资料
        </el-button>
        <el-button 
          v-if="activeTab === 'password'"
          type="primary" 
          @click="handlePasswordChange" 
          :loading="changingPassword"
          class="save-btn"
        >
          修改密码
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getAvatarUrl as buildAvatarUrl, getApiBaseUrl } from '../utils/apiConfig'
import { User, Upload, Message, Lock } from '@element-plus/icons-vue'
import request from '../utils/request'

export default {
  name: 'EditProfileDialog',
  components: {
    User,
    Upload,
    Message,
    Lock
  },
  props: {
    modelValue: {
      type: Boolean,
      default: false
    },
    userInfo: {
      type: Object,
      default: () => ({})
    }
  },
  emits: ['update:modelValue', 'success'],
  setup(props, { emit }) {
    const visible = ref(false)
    const saving = ref(false)
    const changingPassword = ref(false)
    const formRef = ref()
    const passwordFormRef = ref()
    const activeTab = ref('basic')
    
    const formData = reactive({
      userName: '',
      userEmail: '',
      userAvatar: ''
    })
    
    const passwordData = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const rules = {
      userName: [
        { required: true, message: '请输入昵称', trigger: 'blur' },
        { min: 2, max: 20, message: '昵称长度在 2 到 20 个字符', trigger: 'blur' }
      ],
      userEmail: [
        { required: true, message: '请输入邮箱', trigger: 'blur' },
        { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
      ]
    }
    
    const passwordRules = {
      oldPassword: [
        { required: true, message: '请输入当前密码', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请再次输入新密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== passwordData.newPassword) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }
    
    // 上传配置
    const uploadUrl = `${getApiBaseUrl()}/user/avatar`
    const uploadHeaders = {
      'Authorization': `Bearer ${localStorage.getItem('token')}`
    }
    
    // 监听显示状态
    watch(() => props.modelValue, (val) => {
      visible.value = val
      if (val && props.userInfo) {
        // 初始化表单数据
        Object.assign(formData, {
          userName: props.userInfo.userName || '',
          userEmail: props.userInfo.userEmail || '',
          userAvatar: props.userInfo.userAvatar || ''
        })
      }
    })
    
    watch(visible, (val) => {
      emit('update:modelValue', val)
    })
    
    // 获取头像URL
    const getAvatarUrl = (avatar) => buildAvatarUrl(avatar)
    
    // 头像上传前验证
    const beforeAvatarUpload = (file) => {
      const isJPG = file.type === 'image/jpeg' || file.type === 'image/png'
      const isLt2M = file.size / 1024 / 1024 < 2

      if (!isJPG) {
        ElMessage.error('上传头像图片只能是 JPG/PNG 格式!')
      }
      if (!isLt2M) {
        ElMessage.error('上传头像图片大小不能超过 2MB!')
      }
      return isJPG && isLt2M
    }
    
    // 头像上传成功
    const handleAvatarSuccess = (response) => {
      if (response.code === 200) {
        formData.userAvatar = response.data.url
        ElMessage.success('头像上传成功')
        
        // 触发头像更新事件
        const event = new CustomEvent('userAvatarUpdated', {
          detail: { userAvatar: response.data.url }
        })
        window.dispatchEvent(event)
      } else {
        ElMessage.error(response.message || '头像上传失败')
      }
    }
    
    // 保存资料
    const handleSave = async () => {
      try {
        await formRef.value.validate()
        
        saving.value = true
        const response = await request.put('/user/profile', formData)
        
        if (response.code === 200) {
          ElMessage.success('资料更新成功')
          emit('success', formData)
          handleClose()
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        console.error('保存失败:', error)
        if (error !== false) {
          ElMessage.error('保存失败')
        }
      } finally {
        saving.value = false
      }
    }
    
    // 修改密码
    const handlePasswordChange = async () => {
      try {
        await passwordFormRef.value.validate()
        
        changingPassword.value = true
        const response = await request.put('/user/password', {
          oldPassword: passwordData.oldPassword,
          newPassword: passwordData.newPassword
        })
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功')
          // 清空密码表单
          Object.assign(passwordData, {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          })
          activeTab.value = 'basic'
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        console.error('密码修改失败:', error)
        if (error !== false) {
          ElMessage.error('密码修改失败')
        }
      } finally {
        changingPassword.value = false
      }
    }
    
    // 关闭弹窗
    const handleClose = () => {
      visible.value = false
      // 重置表单
      activeTab.value = 'basic'
      Object.assign(passwordData, {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      })
    }
    
    return {
      visible,
      saving,
      changingPassword,
      formRef,
      passwordFormRef,
      activeTab,
      formData,
      passwordData,
      rules,
      passwordRules,
      uploadUrl,
      uploadHeaders,
      getAvatarUrl,
      handleAvatarSuccess,
      beforeAvatarUpload,
      handleSave,
      handlePasswordChange,
      handleClose
    }
  }
}
</script>

<style scoped>
.edit-profile-dialog {
  border-radius: 20px;
  overflow: hidden;
}

.edit-profile-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.edit-profile-dialog :deep(.el-dialog__title) {
  font-size: 20px;
  font-weight: 600;
  color: white;
  letter-spacing: -0.02em;
}

.edit-profile-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 18px;
}

.edit-profile-dialog :deep(.el-dialog__body) {
  padding: 0;
}

/* 确保弹窗显示在最前面 */
.edit-profile-dialog :deep(.el-dialog) {
  z-index: 1001 !important;
}

.edit-profile-dialog :deep(.el-overlay) {
  z-index: 999 !important;
  background-color: rgba(0, 0, 0, 0.5) !important;
}

/* 防止弹窗打开时页面位移 */
body.el-popup-parent--hidden {
  padding-right: 0 !important;
}

.dialog-content {
  padding: 0;
}

.avatar-section {
  text-align: center;
  padding: 30px 20px;
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: white;
  position: relative;
}

.avatar-section::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 20px;
  background: white;
  border-radius: 20px 20px 0 0;
}

.avatar-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  position: relative;
  z-index: 1;
}

.user-avatar {
  border: 4px solid rgba(255, 255, 255, 0.3);
  box-shadow: 0 12px 40px rgba(0, 113, 227, 0.2);
  transition: transform 0.3s ease;
}

.user-avatar:hover {
  transform: scale(1.05);
  box-shadow: 0 16px 50px rgba(0, 113, 227, 0.3);
}

.upload-btn {
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: white;
  border-radius: 20px;
  padding: 8px 16px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.upload-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: translateY(-2px);
}

.profile-tabs {
  padding: 20px 30px 0;
}

.profile-tabs :deep(.el-tabs__header) {
  margin-bottom: 30px;
}

.profile-tabs :deep(.el-tabs__nav-wrap::after) {
  display: none;
}

.profile-tabs :deep(.el-tabs__item) {
  font-size: 16px;
  font-weight: 500;
  color: #6e6e73;
  padding: 0 20px;
  height: 44px;
  line-height: 44px;
  border-radius: 8px 8px 0 0;
  transition: all 0.3s ease;
}

.profile-tabs :deep(.el-tabs__item:hover) {
  color: #0071e3;
  background: rgba(0, 113, 227, 0.05);
}

.profile-tabs :deep(.el-tabs__item.is-active) {
  color: #0071e3;
  font-weight: 600;
  background: rgba(0, 113, 227, 0.05);
}

.profile-tabs :deep(.el-tabs__active-bar) {
  background: #0071e3;
  height: 3px;
}

.profile-form,
.password-form {
  padding: 0 20px 20px;
}

.profile-form .el-form-item,
.password-form .el-form-item {
  margin-bottom: 28px;
}

.profile-form :deep(.el-form-item__label),
.password-form :deep(.el-form-item__label) {
  font-weight: 500;
  color: #1d1d1f;
  font-size: 14px;
}

.form-input {
  border-radius: 12px;
  height: 44px;
}

.form-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #f0f0f0;
  transition: all 0.3s ease;
  background: #ffffff;
}

.form-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.15);
  border-color: #0071e3;
}

.form-input :deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 4px 12px rgba(0, 113, 227, 0.2);
  border-color: #0071e3;
}

.form-input :deep(.el-input__prefix) {
  color: #0071e3;
}



.dialog-footer {
  text-align: center;
  padding: 20px 30px 30px;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border-top: 1px solid #f0f0f0;
}

.cancel-btn {
  min-width: 100px;
  height: 40px;
  border-radius: 20px;
  border: 2px solid #f0f0f0;
  color: #6e6e73;
  background: white;
  margin-right: 12px;
  transition: all 0.3s ease;
  font-weight: 500;
}

.cancel-btn:hover {
  border-color: #0071e3;
  color: #0071e3;
  transform: translateY(-2px);
}

.save-btn {
  min-width: 120px;
  height: 40px;
  border-radius: 20px;
  background: #0071e3;
  border: none;
  color: white;
  font-weight: 500;
  transition: all 0.3s ease;
}

.save-btn:hover {
  background: #0056b3;
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(0, 113, 227, 0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .edit-profile-dialog {
    width: 95% !important;
    margin: 0 auto;
    border-radius: 16px;
  }
  
  .profile-form,
  .password-form {
    padding: 0 15px 15px;
  }
  
  .profile-tabs {
    padding: 15px 20px 0;
  }
  
  .avatar-section {
    padding: 20px 15px;
  }
  
  .dialog-footer {
    padding: 15px 20px 20px;
  }
  

  
  .user-avatar {
    width: 100px;
    height: 100px;
  }
}
</style>
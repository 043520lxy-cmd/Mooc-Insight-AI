import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/user'
        },
        {
            path: '/login',
            name: 'login',
            component: () => import('../views/login/LoginView.vue')
        },
        {
            path: '/register',
            name: 'register',
            component: () => import('../views/register/RegisterView.vue')
        },
        {
            path: '/user',
            component: () => import('../views/user/UserLayout.vue'),
            meta: { requiresAuth: true, role: 'user' },
            children: [
                {
                    path: '',
                    name: 'user-home',
                    component: () => import('../views/user/HomeView.vue')
                },
                {
                    path: 'mooc',
                    name: 'user-mooc',
                    component: () => import('../views/user/MoocView.vue')
                },
                {
                    path: 'category/:id',
                    name: 'user-category',
                    component: () => import('../views/user/CategoryView.vue')
                },
                {
                    path: 'course/:id',
                    name: 'user-course',
                    component: () => import('../views/user/CourseView.vue')
                },
                {
                    path: 'comments/:id',
                    name: 'user-comments',
                    component: () => import('../views/user/UserCommentsView.vue'),
                    props: true
                },
                {
                    path: 'analysis/:id',
                    name: 'user-analysis',
                    component: () => import('../views/user/UserAnalysisView.vue'),
                    props: true
                },
                {
                    path: 'schools',
                    name: 'school-list',
                    component: () => import('../views/user/SchoolListView.vue')
                },
                {
                    path: 'school/:id',
                    name: 'school-detail',
                    component: () => import('../views/user/SchoolDetailView.vue'),
                    props: true
                }
            ]
        },
        {
            path: '/admin',
            name: 'admin-layout',
            component: () => import('../views/admin/AdminHomeView.vue'),
            meta: { requiresAuth: true, role: 'admin' },
            children: [
                {
                    path: '',
                    redirect: '/admin/dashboard'
                },
                {
                    path: 'dashboard',
                    name: 'admin-dashboard',
                    component: () => import('../views/admin/DashboardView.vue'),
                    meta: { requiresAuth: true, role: 'admin' }
                },
                {
                    path: 'users',
                    name: 'admin-users',
                    component: () => import('../views/admin/UserManageView.vue'),
                    meta: { requiresAuth: true, role: 'admin' }
                },
                {
                    path: 'sync',
                    name: 'admin-sync',
                    component: () => import('../views/admin/SyncManageView.vue'),
                    meta: { requiresAuth: true, role: 'admin' }
                }
            ]
        }
    ]
})

// 简化的用户状态管理
// 移除复杂的标签页会话ID逻辑，专注于用户身份验证

// 全局导航守卫
router.beforeEach(async (to, from, next) => {
  console.log('路由跳转:', from.path, '->', to.path)
  
  // 检查路由参数中的 id 是否为有效数字
  if (to.params.id && isNaN(Number(to.params.id))) {
    console.log('无效的 ID 参数:', to.params.id)
    next('/404')
    return
  }
  
  // 窗口独立登录状态管理
  // 使用sessionStorage标识当前窗口的登录状态，防止窗口间互相干扰
  
  const sessionToken = sessionStorage.getItem('token')
  const sessionUserInfo = sessionStorage.getItem('userInfo')
  const localToken = localStorage.getItem('token')
  const localUserInfo = localStorage.getItem('userInfo')
  
  // 窗口ID将在登录成功后生成，这里不预先生成
  
  if (!sessionToken || !sessionUserInfo) {
    // 当前窗口未登录
    if (to.path === '/login' || to.path === '/register') {
      next()
    } else {
      // 检查是否是页面刷新（localStorage有数据但sessionStorage为空且存在窗口ID）
      const existingWindowId = sessionStorage.getItem('window_id')
      if (localToken && localUserInfo && existingWindowId) {
        // 这是页面刷新，恢复当前窗口的登录状态
        sessionStorage.setItem('token', localToken)
        sessionStorage.setItem('userInfo', localUserInfo)
        // 继续执行后续的权限检查
      } else {
        // 新窗口或真正的未登录状态，清除可能存在的窗口ID
        sessionStorage.removeItem('window_id')
        next('/login')
        return
      }
    }
  }
  
  // 获取当前有效的用户信息（可能来自sessionStorage或刚刚恢复的数据）
  const currentUserInfo = sessionStorage.getItem('userInfo')
  
  try {
    const user = JSON.parse(currentUserInfo)
    
    // 检查用户角色权限
    if (to.path.startsWith('/admin') && user.role !== 'admin') {
      console.log('非管理员用户尝试访问管理员页面')
      next('/user')
      return
    }
    
    next()
  } catch (error) {
    console.error('解析用户信息失败:', error)
    // 清除当前窗口的无效用户信息
    sessionStorage.removeItem('token')
    sessionStorage.removeItem('userInfo')
    sessionStorage.removeItem('window_id')
    next('/login')
  }
})

export default router
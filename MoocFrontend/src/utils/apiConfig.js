/**
 * API配置工具
 * 用于动态获取API基础URL，解决部署时的域名问题
 */

/**
 * 获取API基础URL
 * 在开发环境使用localhost，在生产环境使用当前域名
 */
export const getApiBaseUrl = () => {
  const envApi = import.meta.env?.VITE_API_BASE_URL
  if (envApi && typeof envApi === 'string' && envApi.trim() !== '') {
    return envApi.trim()
  }
  const protocol = window.location.protocol
  const hostname = window.location.hostname
  const port = window.location.port
  if (port && port !== '80' && port !== '443') {
    return `${protocol}//${hostname}:${port}/api`
  } else {
    return `${protocol}//${hostname}/api`
  }
}

export const getServerBaseUrl = () => {
  const envApi = import.meta.env?.VITE_API_BASE_URL
  if (envApi && typeof envApi === 'string' && envApi.trim() !== '') {
    try {
      return new URL(envApi.trim()).origin
    } catch {
      return envApi.trim().replace(/\/?api$/, '')
    }
  }
  const protocol = window.location.protocol
  const hostname = window.location.hostname
  const port = window.location.port
  if (port && port !== '80' && port !== '443') {
    return `${protocol}//${hostname}:${port}`
  } else {
    return `${protocol}//${hostname}`
  }
}

/**
 * 获取图片URL
 * @param {string} imagePath 图片路径
 * @returns {string|null} 完整的图片URL
 */
export const getImageUrl = (imagePath) => {
  if (!imagePath) {
    return null
  }
  const raw = String(imagePath)
  const cleaned = raw.replace(/[\[\]"]+/g, '').split(/[\s,|]+/).filter(Boolean)[0] || ''
  if (cleaned.startsWith('http')) {
    return cleaned
  }
  if (cleaned.startsWith('/')) {
    return cleaned
  }
  if (cleaned.startsWith('images/')) {
    return `/${cleaned}`
  }
  if (cleaned.startsWith('logo/')) {
    return `/images/${cleaned}`
  }
  if (cleaned.startsWith('images/logo/')) {
    return `/${cleaned}`
  }
  if (!/\.[a-zA-Z0-9]+$/.test(cleaned)) {
    return `/images/logo/${cleaned}.png`
  }
  return `/images/logo/${cleaned}`
}

/**
 * 获取用户头像URL
 * @param {string} avatarPath 头像路径
 * @returns {string|undefined} 完整的头像URL
 */
export const getAvatarUrl = (avatarPath) => {
  if (!avatarPath) {
    return undefined
  }
  if (avatarPath.startsWith('http')) {
    return avatarPath
  }
  if (avatarPath.startsWith('/')) {
    return avatarPath
  }
  if (avatarPath.startsWith('images/')) {
    return `/${avatarPath}`
  }
  return `/${avatarPath}`
}
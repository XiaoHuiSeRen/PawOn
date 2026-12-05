import axios from 'axios'
import {ElMessage} from 'element-plus'
import router from '@/route/index.ts'

// 基础地址
const BASE_URL = 'http://localhost:8080/'

// 创建 axios 实例
const request = axios.create({
    baseURL: BASE_URL,
    timeout: 10000
})

// ========== 路由前缀 → token key 映射表 ==========
// 注意：管理端前缀要放在前面，因为匹配是"从头开始的字符串匹配"
const PATH_TOKEN_MAP: Array<{ prefix: string; key: string }> = [
    {prefix: '/admin/platform', key: 'admin_token'},
    {prefix: '/admin/station', key: 'station_token'},
    {prefix: '/volunteer', key: 'volunteer_token'}
]

// 按当前路径解析应该用哪个 token key
function resolveTokenKey(path: string): string {
    for (const item of PATH_TOKEN_MAP) {
        if (path.startsWith(item.prefix)) {
            return item.key
        }
    }
    return 'token'
}

// ========== 白名单：不需要 token 的接口 ==========
const WHITE_LIST = ['/auth/login', '/auth/code', '/auth/modifyPassword']

// 请求拦截器：按当前路由前缀携带对应身份的 token
request.interceptors.request.use(
    (config) => {
        const url = config.url || ''

        // 白名单接口直接放行（比如登录、验证码）
        if (WHITE_LIST.some((w) => url.includes(w))) {
            return config
        }

        // 按当前路由前缀决定 token key
        const currentPath = router.currentRoute.value.path
        const tokenKey = resolveTokenKey(currentPath)  // 普通用户时返回 'token'

        const token = tokenKey ? localStorage.getItem(tokenKey) : null
        if (token) {
            config.headers.Authorization = token
        }
        return config
    },
    (error) => {
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    (response) => {
        const res = response.data

        if (res.code === 200) {
            return res.data
        } else {
            ElMessage.error(res.message || '请求失败')
            return Promise.reject(new Error(res.message))
        }
    },
    (error) => {
        // 401 时按当前路径清对应 token 并跳登录
        if (error.response?.status === 401) {
            const currentPath = router.currentRoute.value.path
            const tokenKey = resolveTokenKey(currentPath)

            if (tokenKey === 'token') {
                // 普通用户：清 token，跳用户端登录
                localStorage.removeItem('token')
                ElMessage.warning('登录已过期，请重新登录')
                router.push('/login')
            } else {
                // 管理端：清对应 token，跳管理端登录
                localStorage.removeItem(tokenKey)
                localStorage.removeItem('admin_role')
                ElMessage.warning('登录已过期，请重新登录')
                router.push('/admin/login')
            }
        } else {
            ElMessage.error(error.message || '网络错误')
        }
        return Promise.reject(error)
    }
)

export default request
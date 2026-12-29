import axios from 'axios'
import { ElMessage } from 'element-plus'

const request = axios.create({
    baseURL: '/api',
    timeout: 10000
})

request.interceptors.request.use(config => {
    const user = JSON.parse(localStorage.getItem('user') || 'null')
    if (user) {
        config.headers['X-User-Id'] = user.id
        config.headers['X-User-Role'] = user.role
    }
    return config
})

request.interceptors.response.use(resp => {
    const res = resp.data
    if (res.code !== 200) {
        ElMessage.error(res.message || '请求失败')
        return Promise.reject(new Error(res.message))
    }
    return res.data
}, err => {
    ElMessage.error(err.message || '网络异常')
    return Promise.reject(err)
})

export default request
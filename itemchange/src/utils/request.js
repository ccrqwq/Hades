import axios from "axios";
import router from '@/router'
import { ElMessage } from "element-plus";
// 创建 axios 实例（对象，不是函数）
const request = axios.create({
    baseURL: 'http://localhost:8080', // 修正端口
    timeout: 30000
})

// 请求拦截器
request.interceptors.request.use((config) => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    let user = JSON.parse(localStorage.getItem("user")||"{}")
    config.headers['token'] = user.token 
    return config
}, error => {
    return Promise.reject(error)
});

// 响应拦截器（修复了崩溃问题）
request.interceptors.response.use(
    response => {
        let res = response.data;
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        if(res.code==='401'){
            router.push('/login')
        }
        return res;
    },
    error => {
        // 先判断是否有响应，防止报错
        if (error.response) {
            if (error.response.status === 404) {
                ElMessage.error('未找到请求接口')
            } else if (error.response.status === 500) {
                ElMessage.error('系统异常，请查看后端控制台报错')
            }
        } else {
            // 网络错误/跨域/超时
            ElMessage.error('网络异常或请求超时')
        }
        console.error(error.message)
        return Promise.reject(error)
    }
)

// ✅ 正确导出：不要加 ()
export default request

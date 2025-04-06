import axios from 'axios'
import { Message } from 'element-ui'

//创建 axios 请求实例
const service = axios.create({
    baseURL: '/api',
    timeout: 60000,
    withCredentials: false, // 跨域请求是否需要携带 cookie
})

//创建请求拦截
service.interceptors.request.use(
    (config) => {

        console.log('请求配置', config)
        return config
    },
    (error) => {
        Promise.reject(error)
    }
)

//创建响应拦截
service.interceptors.response.use(
    (res) => {
        console.log('响应结果', res)
        let data = res.data
        // 处理自己的业务逻辑，比如判断 token 是否过期等等
        return data
    },
    (error) => {
        /***** 接收到异常响应的处理开始 *****/
        if (error && error.response) {
            // 1.公共错误处理
            // 2.根据响应码具体处理
            switch (error.response.status) {
                case 400:
                    error.message = '错误请求'
                    break
                case 401:
                    error.message = '未授权，请重新登录'
                    break
                case 403:
                    error.message = '拒绝访问'
                    break
                case 404:
                    error.message = '请求错误,未找到该资源'
                    break
                case 405:
                    error.message = '请求方法未允许'
                    break
                case 408:
                    error.message = '请求超时'
                    break
                case 500:
                    error.message = '服务器端出错'
                    break
                case 501:
                    error.message = '网络未实现'
                    break
                case 502:
                    error.message = '网络错误'
                    break
                case 503:
                    error.message = '服务不可用'
                    break
                case 504:
                    error.message = '网络超时'
                    break
                case 505:
                    error.message = 'http版本不支持该请求'
                    break
                default:
                    error.message = `连接错误${error.response.status}`
            }
        } else {
            // 超时处理
            if (JSON.stringify(error).includes('timeout')) {
                Message.error('服务器响应超时，请刷新当前页')
            }
            error.message = '连接服务器失败'
        }
        console.log(error.message)
        return Promise.resolve(error.response)
    }
)
export default service

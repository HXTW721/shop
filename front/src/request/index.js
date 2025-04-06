import axios from 'axios'
import { Message } from 'element-ui'

//创建 axios 请求实例
const service = axios.create({
    baseURL: '/api', // 基础请求地址
    timeout: 60000, // 请求超时设置，增加到60秒
    withCredentials: false, // 跨域请求是否需要携带 cookie
})

//创建请求拦截
service.interceptors.request.use(
    (config) => {
        // config.data = JSON.stringify(config.data) //数据转化

        //配置请求头 这里不做处理在http做具体处理
        /* config.headers = {
          "Content-Type": "application/json",
        }; */

        /* const token = window.localStorage.getItem('userInfo') //这里取token之前，你肯定需要先拿到token,存一下
        if (token) {
            config.params = {'token':token} //如果要求携带在参数中
            config.headers.token = token //如果要求携带在请求头中
        } */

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
        // 代码块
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
        // Message.error(error.message)
        console.log(error.message)
        /***** 处理结束 *****/
        //如果不需要错误处理，以上的处理过程都可省略
        return Promise.resolve(error.response)
    }
)
export default service

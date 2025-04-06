import service from './index.js'

/**
 * 通用请求方法
 * @param {methodType} 请求方式
 * @param {urlName} 接口名称
 * @param {dataParams} 正常传参
 * @param {url}  请求地址
 * @param {timeout} 超时设置（可选）
 */
/* 通用请求方法 */
export const request = ({ methodType, url, dataParams, timeout }) => {
    methodType = methodType.toUpperCase()
    dataParams = dataParams || ''
    let requestConfig = {
        method: methodType,
        url,
    }
    
    // 如果提供了自定义超时时间，则使用
    if (timeout) {
        requestConfig.timeout = timeout;
    }
    
    switch (methodType) {
        case 'POST':
        case 'PUT':
        case 'DELETE':
            requestConfig.headers = { 'Content-Type': 'application/json' }
            requestConfig.data = dataParams
            break
        case 'GET':
            requestConfig.headers = { 'Content-Type': 'application/x-www-form-urlencoded' }
            requestConfig.params = dataParams
            break
        case 'UPLOAD':
            requestConfig.headers = { 'Content-Type': 'multipart/form-data' }
            requestConfig.method = 'POST'
            requestConfig.data = dataParams
            break
        // 下载excel zip
        case 'DOWNLOAD':
            requestConfig.headers = {
                'Content-Type': 'application/x-www-form-urlencoded',
            }
            requestConfig.method = 'GET'
            requestConfig.params = dataParams
            requestConfig.responseType = 'blob'
            break
        // 下载回显图片
        case 'GETIMAGE':
            requestConfig.headers = { 'Content-Type': 'application/json' }
            requestConfig.method = 'GET'
            requestConfig.params = dataParams
            requestConfig.responseType = 'blob'
            break
        default:
            requestConfig.headers = { 'Content-Type': 'application/json' }
            requestConfig.method = 'POST'
            requestConfig.data = dataParams
            break
    }
    return service(requestConfig)
}

export default request

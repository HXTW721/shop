import request from './http'

export const login = (dataParams) => {
    return request({
        url: '/login',
        methodType: 'post',
        dataParams,
    })
}

export const addStudent = (dataParams) => {
    return request({
        url: '/addStudent',
        methodType: 'post',
        dataParams,
    })
}

export const updateStudent = (dataParams) => {
    return request({
        url: '/updateStudent',
        methodType: 'put',
        dataParams,
    })
}

export const deleteStudent = (dataParams) => {
    return request({
        url: '/deleteStudent',
        methodType: 'delete',
        dataParams,
    })
}

export const getStudents = (dataParams) => {
    return request({
        url: '/getStudents',
        methodType: 'get',
        dataParams,
    })
}

export const getStudent = (dataParams) => {
    return request({
        url: '/getStudent',
        methodType: 'get',
        dataParams,
    })
}

export const getCurrents = (dataParams) => {
    return request({
        url: '/getCurrents',
        methodType: 'get',
        dataParams,
    })
}

export const getCurrent = (dataParams) => {
    return request({
        url: '/getCurrent',
        methodType: 'get',
        dataParams,
    })
}

export const getHistories = (dataParams) => {
    return request({
        url: '/getHistories',
        methodType: 'get',
        dataParams,
    })
}

export const getHistory = (dataParams) => {
    return request({
        url: '/getHistory',
        methodType: 'get',
        dataParams,
    })
}

export const score = (dataParams) => {
    return request({
        url: '/score',
        methodType: 'put',
        dataParams,
    })
}

export const uploadVideoRow = (dataParams) => {
    return request({
        url: '/uploadVideo',
        methodType: 'get',
        dataParams,
    })
}

export const uploadVideo = (dataParams) => {
    return request({
        url: '/uploadVideo',
        methodType: 'upload',
        dataParams,
    })
}

export const report = (dataParams) => {
    return request({
        url: '/report',
        methodType: 'post',
        dataParams,
        timeout: 120000,
    })
}

export const getReportStatus = (dataParams) => {
    return request({
        url: '/report_status',
        methodType: 'get',
        dataParams,
    })
}

export const getAIResponse = (dataParams) => {
    return request({
        url: '/getAIResponse',
        method: 'post',
        data: dataParams,
    })
}

// 流式响应API，使用EventSource
export const getAIStreamResponse = (dataParams, onChunkReceived) => {
    return new Promise((resolve, reject) => {
        const baseURL = process.env.VUE_APP_BASE_API || '/api'
        const url = `${baseURL}/getAIResponse`
        
        // 使用POST发送请求并获取流式响应
        const xhr = new XMLHttpRequest()
        xhr.open('POST', url)
        xhr.setRequestHeader('Content-Type', 'application/json')
        xhr.setRequestHeader('Accept', 'text/event-stream')
        xhr.setRequestHeader('Cache-Control', 'no-cache')
        
        // 设置响应类型为文本流
        xhr.responseType = 'text'
        
        // 用于存储累积的响应数据
        let buffer = ''
        
        // 监听数据块到达
        xhr.onprogress = function() {
            try {
                // 只处理新增的数据
                const newData = xhr.responseText.substring(buffer.length)
                buffer = xhr.responseText
                
                if (newData.trim()) {
                    // 分析事件流数据
                    const chunks = newData.split('\n\n')
                    chunks.forEach(chunk => {
                        // 处理消息事件
                        if (chunk.includes('event: message')) {
                            const dataLine = chunk.split('\n').find(line => line.startsWith('data: '))
                            if (dataLine) {
                                try {
                                    const data = JSON.parse(dataLine.substring(6))
                                    if (data.chunk) {
                                        // 确保保留原始格式，包括换行符和空格
                                        const formattedChunk = data.chunk
                                        console.log('收到数据块:', formattedChunk.length, '字符')
                                        onChunkReceived(formattedChunk)
                                    }
                                } catch (e) {
                                    console.error('解析数据失败:', e, dataLine)
                                }
                            }
                        }
                        // 处理错误事件
                        else if (chunk.includes('event: error')) {
                            const dataLine = chunk.split('\n').find(line => line.startsWith('data: '))
                            if (dataLine) {
                                try {
                                    const data = JSON.parse(dataLine.substring(6))
                                    console.error('服务器错误:', data.error)
                                    reject(new Error(data.error))
                                } catch (e) {
                                    console.error('解析错误数据失败:', e)
                                    reject(e)
                                }
                            }
                        }
                    })
                }
            } catch (error) {
                console.error('解析响应时出错:', error)
            }
        }
        
        xhr.onload = function() {
            if (xhr.status >= 200 && xhr.status < 300) {
                resolve()
            } else {
                reject(new Error(`HTTP 错误: ${xhr.status}`))
            }
        }
        
        xhr.onerror = function() {
            reject(new Error('网络错误'))
        }
        
        // 发送请求
        xhr.send(JSON.stringify({...dataParams, streaming: true}))
    })
}

// 留言相关的API
export const sendMessage = (dataParams) => {
    return request({
        url: '/sendMessage',
        methodType: 'post',
        dataParams,
    })
}

export const getMessages = (dataParams) => {
    return request({
        url: '/getMessages',
        methodType: 'get',
        dataParams,
    })
}

export const getUnreadCount = (dataParams) => {
    return request({
        url: '/getUnreadCount',
        methodType: 'get',
        dataParams,
    })
}

export const getTeachers = (dataParams) => {
    return request({
        url: '/getTeachers',
        methodType: 'get',
        dataParams,
    })
}

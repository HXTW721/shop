const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
    transpileDependencies: true,
    devServer: {
        port: 8080,
        open: true,
        proxy: {
            //axios跨域改造 by zhengkai.blog.csdn.net
            '/api': {
                target: 'http://127.0.0.1:5000', // 你请求的第三方接口
                changeOrigin: true, // 在本地会创建一个虚拟服务端，然后发送请求的数据，并同时接收请求的数据，这样服务端和服务端进行数据的交互就不会有跨域问题
                pathRewrite: {
                    // 路径重写，
                    '^/api': '', // 替换target中的请求地址，也就是说/api=/target，请求target这个地址的时候直接写成/api即可。
                },
            },
            // 添加视频文件的代理
            '/videos': {
                target: 'http://127.0.0.1:5000',
                changeOrigin: true,
            },
            // 添加备用视频文件的代理
            '/static_videos': {
                target: 'http://127.0.0.1:5000',
                changeOrigin: true,
            },
            // 添加转换视频的代理
            '/convert_video': {
                target: 'http://127.0.0.1:5000',
                changeOrigin: true,
            },
        },
    },
    chainWebpack: (config) => {
        config.plugin('html').tap((args) => {
            args[0].title = 'AI辅助体育教学平台'
            return args
        })
    },
})

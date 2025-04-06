# 安装环境与使用

需要 Python 和 Node.js

## 1. 前端

### 1.1 进入项目目录

    cd /front

### 1.2 安装依赖

    npm install

### 1.3 启动前端

    npm run serve

### 1.4 构建生产版本

    npm run build

## 2. 后端

### 2.1 进入项目目录

    cd AISports

### 2.2 安装依赖

    pip install -r requirements.txt

### 2.3 添加数据库

    1. 执行 SQL 语句
    source 文件所在路径/ai_db.sql和create_messages_table.sql;

    2. 修改app.py文件中的数据库连接
    conn = pymysql.connect(host='127.0.0.1', port=3306, user='root', password='3290321815', db='ai_db', charset='utf8')

### 2.4 启动后端

    python app.py

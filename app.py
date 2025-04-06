from threading import Thread

import pymysql
from flask import Flask, jsonify, request, send_from_directory, send_file, Response, stream_with_context
from flask_cors import *

from mian import *
from AIGC import *
import os
from langchain_community.llms.baidu_qianfan_endpoint import QianfanLLMEndpoint
import json
import sys
import time
import datetime

app = Flask(__name__)
# 配置CORS，确保流式响应可以跨域工作
CORS(app, supports_credentials=True, resources={r"/*": {
    "origins": "*",
    "allow_headers": "*",
    "expose_headers": "*",
    "methods": ["GET", "POST", "PUT", "DELETE", "OPTIONS"]
}})

# 用于跟踪报告生成状态的全局字典
report_status = {}

def getConnection():
    conn = pymysql.connect(host='127.0.0.1', port=3306, user='root', password='3290321815', db='ai_db', charset='utf8')
    return conn


@app.route('/login', methods=['POST'])
def login():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    username = data['username']
    password = data['password']
    identity = data['identity']
    if username and password:
        if identity == '学生':
            cursor.execute("select uid,name from students where uid = %s and password = %s", (username, password))
            result = cursor.fetchone()
            conn.close()
            if result:
                resdata = [
                    {
                        'uid': result[0],
                        'name': result[1],
                        'identity': identity
                    }
                ]
                return jsonify({"code": 200, "data": resdata, "msg": "登录成功"}), 200
            else:
                return jsonify({"code": 1002, "msg": "用户名或密码错误"})
        if identity == '教师':
            cursor.execute("select uid,name from teacher where uid = %s and password = %s", (username, password))
            result = cursor.fetchone()
            conn.close()
            if result:
                data = [
                    {
                        'uid': result[0],
                        'name': result[1],
                        'identity': identity
                    }
                ]
                return jsonify({"code": 200, "data": data, "msg": "登录成功"})
            else:
                return jsonify({"code": 1002, "msg": "用户名或密码错误"})
    else:
        conn.close()
        return jsonify({"code": 1001, "msg": "用户名或密码不能为空"})


@app.route('/addStudent', methods=['POST'])
def add_student():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    uid = data['uid']
    name = data['name']
    password = data['password']
    gender = data['gender']
    age = data['age']
    height = data['height']
    weight = data['weight']
    cursor.execute("insert into students(uid,name,password,gender,age,height,weight) values(%s,%s,%s,%s,%s,%s,%s)", (uid, name, password, gender, age, height, weight))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'pull-up'))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'push-up'))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'sit-up'))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'walk'))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'squat'))
    cursor.execute("insert into current(uid,name,video,type) values(%s,%s,%s,%s)", (uid, name, '未上传', 'jump'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'pull-up'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'push-up'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'sit-up'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'walk'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'squat'))
    cursor.execute("insert into history(uid,name,type) values(%s,%s,%s)", (uid, name, 'jump'))
    conn.commit()
    conn.close()
    return jsonify({"msg": "添加成功"}), 200


@app.route('/deleteStudent', methods=['DELETE'])
def delete_student():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    uid = data['uid']
    cursor.execute("delete from students where uid = %s", (uid))
    cursor.execute("delete from current where uid = %s", (uid))
    cursor.execute("delete from history where uid = %s", (uid))
    conn.commit()
    conn.close()
    return jsonify({"msg": "删除成功"}), 200


@app.route('/updateStudent', methods=['PUT'])
def update_student():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    uid = data['uid']
    name = data['name']
    password = data['password']
    gender = data['gender']
    age = data['age']
    height = data['height']
    weight = data['weight']
    cursor.execute(
        "update students set name=%s, password=%s, gender=%s, age=%s, height=%s, weight=%s where uid = %s",
        (name, password, gender, age, height, weight, uid))
    cursor.execute("update current set name= %s where uid = %s", (name, uid))
    conn.commit()
    conn.close()
    return jsonify({"msg": "修改成功"}), 200


@app.route('/getStudents', methods=['GET'])
def get_students():
    conn = getConnection()
    cursor = conn.cursor()

    cursor.execute("select * from students")
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


@app.route('/getStudent', methods=['GET'])
def get_student():
    conn = getConnection()
    cursor = conn.cursor()

    uid = request.args.get('uid')
    cursor.execute("select * from students where uid = %s", uid)
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


@app.route('/getCurrents', methods=['GET'])
def get_currents():
    conn = getConnection()
    cursor = conn.cursor()

    cursor.execute("select * from current")
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


@app.route('/getCurrent', methods=['GET'])
def get_current():
    conn = getConnection()
    cursor = conn.cursor()

    uid = request.args.get('uid')
    cursor.execute("select * from current where uid = %s", uid)
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


@app.route('/getHistories', methods=['GET'])
def get_histories():
    conn = getConnection()
    cursor = conn.cursor()

    cursor.execute("select * from history")
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


@app.route('/getHistory', methods=['GET'])
def get_history():
    conn = getConnection()
    cursor = conn.cursor()

    uid = request.args.get('uid')
    cursor.execute("select * from history where uid = %s", uid)
    rows = cursor.fetchall()
    data = []
    for row in rows:
        list = {}
        for index in range(len(cursor.description)):
            key = cursor.description[index][0]
            if key == 'createTime':
                list[key] = row[index].strftime("%Y-%m-%d %H:%M:%S")
            else:
                list[key] = row[index]
        data.append(list)
    conn.close()
    return data


id = 0
type = ''
file_name = ''


def run_main(file_path, file_name, type):
    result = main(file_path, file_name, type)

    conn = getConnection()
    cursor = conn.cursor()
    cursor.execute("update current set count = %s where id = %s", (result, id))
    conn.commit()
    conn.close()


@app.route('/uploadVideo', methods=['GET', 'POST'])
def upload_video():
    if request.method == 'GET':
        conn = getConnection()
        cursor = conn.cursor()

        global id, type, file_name
        id = request.args.get('id')
        type = request.args.get('type')
        return jsonify({"msg": "获取id和type成功"}), 200
    elif request.method == 'POST':
        file = request.files['file']
        print(file)
        if file:
            file_name = file.filename
            file_path = os.getcwd() + '\\videos\\' + file_name
            file.save(os.path.join(os.getcwd() + '\\videos\\', file_name))

            ALLOWED_EXTENSIONS = {'mp4', 'avi'}
            if not file.filename.lower().endswith(tuple(ALLOWED_EXTENSIONS)):
                return jsonify({"msg": "不支持的视频格式"}), 400

            conn = getConnection()
            cursor = conn.cursor()
            cursor.execute("update current set video = %s where id = %s", (file_name, id))
            conn.commit()
            conn.close()

            thread = Thread(target=run_main, args=(file_path, file_name, type))
            thread.start()

            return jsonify({"msg": "上传成功"}), 200
        else:
            return jsonify({"msg": "未找到上传的文件"}), 400
        pass


@app.route('/score', methods=['PUT'])
def score():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    id = data['id']
    point = data['point']
    cursor.execute("update current set score = %s where id = %s", (point, id))
    conn.commit()
    conn.close()
    return jsonify({"msg": "打分成功"}), 200

@app.route("/report", methods=['post'])
def report():
    conn = getConnection()
    cursor = conn.cursor()

    data = request.json
    print(data)
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][2], data[4][0][0], data[0][0][3], data[3][0][2]))
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][3], data[4][0][1], data[0][0][3], data[3][0][3]))
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][4], data[4][0][2], data[0][0][3], data[3][0][4]))
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][5], data[4][0][3], data[0][0][3], data[3][0][5]))
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][6], data[4][0][4], data[0][0][3], data[3][0][6]))
    cursor.execute('update history set count = %s, score = %s where uid = %s and type = %s', (data[2][0][7], data[4][0][5], data[0][0][3], data[3][0][7]))
    cursor.execute('update current set video = %s, count = %s, score = %s where uid = %s', ('未上传', '', '', data[0][0][3]))
    conn.commit()
    conn.close()
    
    # 创建异步线程处理报告生成
    def generate_report_thread():
        try:
            # 设置状态为生成中
            report_status[data[0][0][3]] = {
                "status": "generating",
                "message": "报告生成中",
                "name": data[0][0][0]
            }
            
            # 生成报告
            merge(data[0], data[3], data[1], data[2], data[5], data[4])
            
            # 更新状态为已完成
            report_status[data[0][0][3]] = {
                "status": "completed",
                "message": f"{data[0][0][0]}的报告已生成完成",
                "name": data[0][0][0]
            }
            print(f"报告生成完成: {data[0][0][0]}")
        except Exception as e:
            # 更新状态为失败
            report_status[data[0][0][3]] = {
                "status": "failed",
                "message": f"报告生成失败: {str(e)}",
                "name": data[0][0][0]
            }
            print(f"报告生成错误: {str(e)}")
    
    # 启动异步线程
    report_thread = Thread(target=generate_report_thread)
    report_thread.daemon = True  # 设置为后台线程
    report_thread.start()

    response = {"code": 0, "msg": '报告正在生成中，请稍后查看'}
    print("============ 发送给前端的响应 ============")
    print(f"响应内容: {response}")
    print("=========================================")
    return jsonify(response)



@app.route("/report_status", methods=['GET'])
def get_report_status():
    token_dict = request.args
    # 注意这里的id如何获取
    if 'id' in token_dict:
        id = token_dict['id']
        if os.path.exists("Report/{}".format(id)):
            return jsonify({"status": True})
        else:
            return jsonify({"status": False})
    else:
        return jsonify({"status": False})


# AI助手接口
@app.route("/getAIResponse", methods=['POST'])
def get_ai_response():
    try:
        data = request.json
        question = data.get('question', '')
        streaming = data.get('streaming', False)  # 是否启用流式响应
        
        if not question:
            return jsonify({"error": "问题不能为空"}), 400
            
        # 设置环境变量
        os.environ["QIANFAN_AK"] = "YYK6MuZFplnpW5TR0zmz2Sdz"
        os.environ["QIANFAN_SK"] = "b0OvZP5hzJvTTe21vbApLWQ2nIPPDIGt"
        
        # 添加体育相关的上下文提示
        sport_context = """作为一个体育领域的AI助手，我可以回答关于各种体育项目、训练方法、健康建议等问题。
        请针对体育相关的问题提供专业、准确的回答。如果问题不是体育相关的，请礼貌地引导用户提出体育方面的问题。
        """
        
        full_prompt = f"{sport_context}\n\n用户问题: {question}"
        
        # 根据是否需要流式响应选择不同处理方式
        if streaming:
            # 流式响应，用于实时显示
            response = Response(
                stream_with_context(stream_ai_response(full_prompt)),
                mimetype='text/event-stream'
            )
            # 添加必要的头部
            response.headers['Content-Type'] = 'text/event-stream'
            response.headers['Cache-Control'] = 'no-cache, no-transform'
            response.headers['Connection'] = 'keep-alive'
            response.headers['X-Accel-Buffering'] = 'no'
            response.headers['Transfer-Encoding'] = 'chunked'
            # CORS 相关头部
            response.headers['Access-Control-Allow-Origin'] = '*'
            return response
        else:
            # 普通响应
            llm = QianfanLLMEndpoint(model='ERNIE-4.0-8K', streaming=False)
            response = llm(full_prompt)
            return jsonify({"answer": response})
    except Exception as e:
        print(f"AI处理错误: {str(e)}")
        return jsonify({"error": f"AI处理错误: {str(e)}"}), 500

# 流式响应生成函数
def stream_ai_response(prompt):
    try:
        # 初始化流式模型
        llm = QianfanLLMEndpoint(model='ERNIE-4.0-8K', streaming=True)
        
        # 发送初始保持连接信号
        yield 'event: ping\ndata: connected\n\n'
        
        # 逐块生成并返回
        for chunk in llm.stream(prompt):
            if chunk:
                # 返回规范的SSE格式数据
                message = json.dumps({'chunk': chunk})
                yield f'event: message\ndata: {message}\n\n'
                # 插入空注释行，强制刷新
                yield f': keepalive\n\n'
    except Exception as e:
        error_message = json.dumps({'error': str(e)})
        yield f'event: error\ndata: {error_message}\n\n'

# 处理留言相关的API
@app.route("/sendMessage", methods=['POST'])
def send_message():
    conn = getConnection()
    cursor = conn.cursor()
    
    data = request.json
    sender_id = data['senderId']
    sender_name = data['senderName']
    receiver_id = data['receiverId']
    content = data['content']
    sender_type = data['senderType']  # "student" 或 "teacher"
    current_time = time.strftime("%Y-%m-%d %H:%M:%S", time.localtime())
    
    try:
        cursor.execute("INSERT INTO messages (sender_id, sender_name, receiver_id, content, sender_type, status, create_time) VALUES (%s, %s, %s, %s, %s, %s, %s)", 
                      (sender_id, sender_name, receiver_id, content, sender_type, "unread", current_time))
        conn.commit()
        return jsonify({"code": 200, "msg": "留言发送成功"})
    except Exception as e:
        print(f"发送留言时出错: {str(e)}")
        return jsonify({"code": 500, "msg": f"留言发送失败: {str(e)}"}), 500
    finally:
        conn.close()

@app.route("/getMessages", methods=['GET'])
def get_messages():
    conn = getConnection()
    cursor = conn.cursor()
    
    user_id = request.args.get('userId')
    user_type = request.args.get('userType')  # "student" 或 "teacher"
    
    try:
        if user_type == "student":
            # 学生查看与特定老师的对话
            teacher_id = request.args.get('teacherId')
            cursor.execute("""
                SELECT * FROM messages 
                WHERE (sender_id = %s AND receiver_id = %s) 
                OR (sender_id = %s AND receiver_id = %s)
                ORDER BY create_time ASC
            """, (user_id, teacher_id, teacher_id, user_id))
        else:
            # 老师查看与特定学生的对话
            student_id = request.args.get('studentId')
            print(f"教师查询消息: 教师ID={user_id}, 学生ID={student_id}")
            cursor.execute("""
                SELECT * FROM messages 
                WHERE (sender_id = %s AND receiver_id = %s) 
                OR (sender_id = %s AND receiver_id = %s)
                ORDER BY create_time ASC
            """, (user_id, student_id, student_id, user_id))
            
            # 打印查询结果数量
            results = cursor.fetchall()
            count = len(results)
            print(f"查询到 {count} 条消息记录")
            
            # 打印每条记录的关键字段
            for i, row in enumerate(results):
                print(f"记录 {i+1}: id={row[0]}, sender_id={row[1]}, content={row[4][:20]}...")
            
            # 将学生发送的未读消息标记为已读
            cursor.execute("""
                UPDATE messages 
                SET status = 'read' 
                WHERE sender_id = %s AND receiver_id = %s AND status = 'unread'
            """, (student_id, user_id))
            conn.commit()
            
            # 逐条处理查询结果
            messages = []
            for row in results:
                try:
                    message = {
                        'id': row[0],
                        'senderId': row[1],
                        'senderName': row[2],
                        'receiverId': row[3],
                        'content': row[4],
                        'senderType': row[5],
                        'status': row[6],
                        'createTime': str(row[7]) if row[7] else ""
                    }
                    messages.append(message)
                    print(f"成功处理消息ID={row[0]}")
                except Exception as e:
                    print(f"处理消息记录出错: ID={row[0]}, 错误: {str(e)}")
            
            print(f"返回 {len(messages)} 条消息记录")
            return jsonify(messages)
            
        # 其他类型的用户查询(student)
        messages = []
        results = cursor.fetchall()
        for row in results:
            messages.append({
                'id': row[0],
                'senderId': row[1],
                'senderName': row[2],
                'receiverId': row[3],
                'content': row[4],
                'senderType': row[5],
                'status': row[6],
                'createTime': str(row[7]) if isinstance(row[7], datetime.datetime) else row[7]
            })
        
        return jsonify(messages)
    except Exception as e:
        print(f"获取留言时出错: {str(e)}")
        return jsonify({"code": 500, "msg": f"获取留言失败: {str(e)}"}), 500
    finally:
        conn.close()

@app.route("/getUnreadCount", methods=['GET'])
def get_unread_count():
    conn = getConnection()
    cursor = conn.cursor()
    
    user_id = request.args.get('userId')
    
    try:
        # 获取教师收到的每个学生的未读消息数量
        cursor.execute("""
            SELECT sender_id, COUNT(*) as unread_count 
            FROM messages 
            WHERE receiver_id = %s AND status = 'unread' AND sender_type = 'student'
            GROUP BY sender_id
        """, (user_id,))
        
        unread_counts = {}
        results = cursor.fetchall()
        for row in results:
            unread_counts[row[0]] = row[1]
        
        return jsonify(unread_counts)
    except Exception as e:
        print(f"获取未读消息数量时出错: {str(e)}")
        return jsonify({"code": 500, "msg": f"获取未读消息数量失败: {str(e)}"}), 500
    finally:
        conn.close()

@app.route("/getTeachers", methods=['GET'])
def get_teachers():
    conn = getConnection()
    cursor = conn.cursor()
    
    try:
        cursor.execute("SELECT uid, name FROM teacher")
        
        teachers = []
        results = cursor.fetchall()
        for row in results:
            teachers.append({
                'uid': row[0],
                'name': row[1]
            })
        
        return jsonify(teachers)
    except Exception as e:
        print(f"获取教师列表时出错: {str(e)}")
        return jsonify({"code": 500, "msg": f"获取教师列表失败: {str(e)}"}), 500
    finally:
        conn.close()

if __name__ == '__main__':
    app.run(host='0.0.0.0',debug=True, threaded=True)

import cv2
import time
import sys
import numpy as np
import mediapipe as mp
from GestureScore.utils import *
from GestureScore.body_part_angle import *
from GestureScore.types_of_exercise import TypeOfExercise

import tkinter as tk
from threading import Thread
from tkinter import filedialog
import os


def open_file_dialog():
    # 创建一个Tkinter窗口实例（隐藏）
    root = tk.Tk()
    root.withdraw()  # 隐藏主窗口
    # 打开文件对话框并获取文件路径
    file_path = filedialog.askopenfilename()
    # 如果用户选择了文件
    if file_path:
        # 提取文件名
        file_name = os.path.basename(file_path)
        print(f"文件路径: {file_path}")
        print(f"文件名: {file_name}")
        return file_path, file_name
    else:
        # 用户取消了操作
        return None, None


class VideoProcessor(Thread):
    def __init__(self, file_path, exercise_type, output_file):
        super(VideoProcessor, self).__init__()
        self.file_path = file_path
        self.exercise_type = exercise_type
        self.cap = cv2.VideoCapture(file_path)
        self.running = True
        self.pause = False
        self.avg_score = 0
        self.output_file = output_file
        self.calc = 0
        # 获取视频宽度、高度和帧率
        self.fps = int(self.cap.get(cv2.CAP_PROP_FPS))
        # 创建一个VideoWriter对象
        fourcc = cv2.VideoWriter_fourcc(*'H264')  # 或者尝试 'XVID', 'MJPG' 等
        self.out = cv2.VideoWriter(self.output_file, fourcc, self.fps, (1200, 680))

    def run(self):
        print(f"开始处理视频: {self.file_path}")
        try:
            prevTime = 0
            count = []  # 将count初始化移到循环外部
            mp_pose = mp.solutions.pose
            pose = mp_pose.Pose(min_detection_confidence=0.5, min_tracking_confidence=0.5)
            counter = 0
            status = True
            avg_score = 0
            prev_time = time.time()
            sum = 0
            while self.running and self.cap.isOpened():
                ret, frame = self.cap.read()
                if not ret:
                    break

                frame = cv2.resize(frame, (1000, 680))
                frame = cv2.cvtColor(cv2.cvtColor(frame, cv2.COLOR_BGR2RGB), cv2.COLOR_RGB2BGR)
                results = pose.process(cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))

                try:
                    landmarks = results.pose_landmarks.landmark
                    counter, status, avg_score = TypeOfExercise(landmarks).calculate_exercise(self.exercise_type, counter, status, avg_score)
                    # 可以选择性地注释掉下面的print语句，以避免在控制台打印每个计数
                    # print(counter)
                    count.append(counter)
                except Exception as e:
                    print(f"Error processing frame: {e}")
                    continue

                # 显示score_table.png
                score_table = TypeOfExercise(landmarks).score_table(self.exercise_type, counter, status, avg_score)
                # cv2.imshow("Score Table", score_table)

                mp_drawing = mp.solutions.drawing_utils  # 引入绘制工具
                # 绘制姿态关键点
                if results.pose_landmarks:
                    mp_drawing.draw_landmarks(frame, results.pose_landmarks, mp_pose.POSE_CONNECTIONS)
                # 显示FPS
                currTime = time.time()
                fps = 1 / (currTime - prevTime)
                prevTime = currTime
                cv2.putText(frame, f'FPS: {int(fps)}', (20, 70), cv2.FONT_HERSHEY_PLAIN, 3, (0, 255, 0), 6)
                # 显示图像帧
                # cv2.imshow('MediaPipe Pose',frame)

                # 调整score_table的大小以匹配视频帧的高度
                score_table_height, score_table_width = score_table.shape[:2]
                frame_height, frame_width = frame.shape[:2]
                scale_percent = frame_height / score_table_height if score_table_height > 0 else 1
                new_score_table_width = int(score_table_width * scale_percent)
                score_table = cv2.resize(score_table, (new_score_table_width, frame_height))
                # Combine the frames horizontally
                # combined = np.hstack((frame, score_table))
                combined = cv2.hconcat([frame, score_table])
                # Display the combined frame
                combined = cv2.resize(combined, (1200, 680))

                # 写入合并后的帧到视频文件
                self.out.write(combined)

                # 按'q'键退出循环
                # if cv2.waitKey(10) & 0xFF == ord('q'):
                #     break

            # 检查count列表是否为空，如果不为空则打印最后一个元素
            if count:
                print(count[-1])  # 最终的运动个数
                self.calc = count[-1]
            else:
                print("No counts were recorded.")

            # 释放资源
            self.cap.release()
            self.out.release()
            cv2.destroyAllWindows()

            print(f"视频处理完成，已保存到: {self.output_file}")
        except Exception as e:
            print(f"视频处理失败: {str(e)}")

    def get_result(self):
        return self.calc


def main(file_path, file_name, exercise_type):
    if file_path:
        base_path = os.getcwd()
        output_dir = os.path.join(base_path, 'front', 'public', 'videos')
        if not os.path.exists(output_dir):
            os.makedirs(output_dir)
        output_file = os.path.join(output_dir, file_name)
        print(f"输出文件路径: {output_file}")
        processor = VideoProcessor(file_path, exercise_type, output_file)
        processor.start()
        processor.join()
    return processor.get_result()

# if __name__ == "__main__":
#     main()

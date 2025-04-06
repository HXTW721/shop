import os

from pyecharts import options as opts
from pyecharts.charts import Radar, Page
from pyecharts.components import Table
from pyecharts.options import ComponentTitleOpts
from langchain.prompts.chat import (
    ChatPromptTemplate,
    SystemMessagePromptTemplate,
    HumanMessagePromptTemplate,
)
from langchain_community.llms import QianfanLLMEndpoint
from bs4 import BeautifulSoup


# student = [["小明", "男", 18]]
# last_results = [[175, 70, 5, 70, 10, 50, 6, 61]]
# current_results = [[175, 72, 6, 65, 10, 50, 6, 61]]
#
# # 成绩参考值
# scoreReference = [[172, 73, 6, 142, 15, 80, 6, 61],[170, 65, 6, 142, 12, 80, 6, 61,]]
#
# # 成绩
# scores = [[5, 3, 5, 3, 3, 3, 5, 3,]]
#
# # 项目
# physical_items = [['height', 'weight', 'pull-up', 'push-up', 'sit-up', 'walk', 'squat', 'jump']]


def create_chart(physical_items, last_results, current_results, scoreReference, scores):
    # 创建雷达图对象
    radar = Radar()
    # 添加雷达图指标
    radar.add_schema(schema=[
        opts.RadarIndicatorItem(name="身高", max_=180),
        opts.RadarIndicatorItem(name="体重", max_=100),
        opts.RadarIndicatorItem(name="上肢力量", max_=50),
        opts.RadarIndicatorItem(name="灵敏性", max_=50),
        opts.RadarIndicatorItem(name="柔韧性", max_=50),
        opts.RadarIndicatorItem(name="平衡力", max_=50),
        opts.RadarIndicatorItem(name="下肢力量", max_=50),
        opts.RadarIndicatorItem(name="协调性", max_=50),
    ])

    # 添加数据到雷达图
    radar.add("计数",current_results)  # 假设last_results是一个列表或可以转换为列表的对象
    radar.add("上次计数", last_results)  # 同上
    radar.add("成绩参考值", scoreReference)  # 使用iloc获取第一行并转换为列表

    # 设置系列选项和全局选项
    radar.set_series_opts(label_opts=opts.LabelOpts(is_show=False))
    radar.set_global_opts(title_opts=opts.TitleOpts(title="综合体能分析"),
                          legend_opts=opts.LegendOpts(selected_mode="single"))

    # 函数2：表格
    table = Table()
    headers = ["项目", "成绩", "上次成绩", "分数（满分5分）", "成绩参考值"]
    rows = [list(z) for z in zip(physical_items[0], last_results[0], current_results[0], scores[0], scoreReference[0])]  # 改名称
    table.add(headers, rows)
    # 移除不兼容的ComponentTitleOpts配置
    # table.set_global_opts(
    #     title_opts=ComponentTitleOpts(
    #         title="体测成绩单",
    #         subtitle="详细数据对比"
    #     )
    # )

    # 使用SimplePageLayout而不是DraggablePageLayout，禁用拖拽和Save Config按钮
    page = Page(layout=Page.SimplePageLayout)
    page.add(radar, table)

    # print(page.render_embed())
    # return page.render("./front/public/page.html")
    return page.render_embed()


# 函数3：大模型
def generate_advice(student, current_results):
    os.environ["QIANFAN_AK"] = "YYK6MuZFplnpW5TR0zmz2Sdz"
    os.environ["QIANFAN_SK"] = "b0OvZP5hzJvTTe21vbApLWQ2nIPPDIGt"


    llm_wenxin = QianfanLLMEndpoint(model = "ERNIE-4.0-8K")

    print(f"当前使用的千帆模型: {llm_wenxin.model_name if hasattr(llm_wenxin, 'model_name') else 'ERNIE-Bot（默认）'}")

    template = "请回答以下问题，只需提意见不要提多余问题"
    system_message_prompt = SystemMessagePromptTemplate.from_template(template)
    # 改个人信息数据，参考值标准唯一（男女区别）
    human_template = "{name}，性别：{gender}，年龄：{age}，身高：{height}cm，体重:{weight}kg，上肢力量：引体向上{pull_up}个，灵敏性：俯卧撑{push_up}个，柔韧性：仰卧起坐{sit_up}个，平衡力：{walk}，下肢力量：深蹲{squat}个，协调性：跳绳{jump}个，请根据以上几个数值，从身体基本参数、运动结果分析、动作发展、运动心理四方面提供意见"
    human_message_prompt = HumanMessagePromptTemplate.from_template(human_template)
    chat_prompt = ChatPromptTemplate.from_messages([system_message_prompt, human_message_prompt])
    # 获取格式化后的消息的聊天完成结果
    formatted_prompt = chat_prompt.format_prompt(name={student[0][0]},
                                                 gender={student[0][1]},
                                                 age={student[0][2]},
                                                 height={current_results[0][0]},
                                                 weight={current_results[0][1]},
                                                 pull_up={current_results[0][2]},
                                                 push_up={current_results[0][3]},
                                                 sit_up={current_results[0][4]},
                                                 walk={current_results[0][5]},
                                                 squat={current_results[0][6]},
                                                 jump={current_results[0][7]}).to_string()  # 改人名

    # 分割字符串以获取问题部分
    # 假设系统提示和问题之间有一个换行符
    question_parts = formatted_prompt.split('\n')
    if len(question_parts) > 1:
        # 提取第二个部分，即问题本身
        question = question_parts[1].strip()  # 使用strip()方法去除可能的空白字符
        # 检查问题是否以"Human:"开头，并删除这个前缀
        if question.startswith("Human:"):
            question = question[6:]  # 6是"Human:"的长度
    else:
        # 如果没有找到分隔符，可能出现了意外情况，需要处理
        question = formatted_prompt
    print(question)

    # 调用千帆API
    answer = llm_wenxin.invoke(formatted_prompt)
    
    # 打印原始响应内容
    print("============ 千帆API响应内容 ============")
    print(f"响应类型: {type(answer)}")
    print(f"响应内容: {answer}")
    print("=========================================")
    
    if answer.startswith("System"):
        answer = answer[7:]  # 6是"system"的长度
    # print(answer)
    return answer


def merge(student, physical_items, last_results, current_results, scoreReference, scores):
    # 输入数据检查与预处理
    print("输入数据检查:")
    print(f"student: {student}")
    print(f"physical_items: {physical_items}")
    print(f"last_results: {last_results}")
    print(f"current_results: {current_results}")
    print(f"scoreReference: {scoreReference}")
    print(f"scores: {scores}")
    
    # 确保scores有值
    if not scores or len(scores) == 0 or not scores[0]:
        print("分数数组为空，使用默认值")
        scores = [["0"] * 8]  # 创建一个包含8个"0"的默认分数数组
    elif len(scores[0]) < 8:
        # 如果分数数组长度不足，补充默认值
        print(f"分数数组长度不足: {len(scores[0])}/8，补充默认值")
        scores[0].extend(["0"] * (8 - len(scores[0])))
    
    try:
        # 尝试创建图表
        try:
            if student[0][1] == "男":
                page = create_chart(physical_items, last_results, current_results, scoreReference[0], scores)
            elif student[0][1] == "女":
                page = create_chart(physical_items, last_results, current_results, scoreReference[1], scores)
            else:
                # 默认使用男性标准
                page = create_chart(physical_items, last_results, current_results, scoreReference[0], scores)
        except Exception as chart_error:
            print(f"图表创建失败: {str(chart_error)}")
            # 如果图表创建失败，使用简单的HTML页面替代
            page = """
            <div>
                <h1>图表生成失败</h1>
                <p>很抱歉，由于技术原因无法生成图表。但我们仍然会提供文字分析。</p>
            </div>
            """
            
        # 尝试生成建议文本    
        try:
            answer = generate_advice(student, current_results)
            
            # 打印最终处理后的建议内容
            print("============ 最终处理后的建议内容 ============")
            print(f"建议类型: {type(answer)}")
            print(f"建议内容: {answer}")
            print("=============================================")
        except Exception as advice_error:
            print(f"建议生成失败: {str(advice_error)}")
            answer = "由于数据不完整或系统错误，无法生成详细的体能分析建议。请确保所有测试项目数据完整或联系系统管理员。"
        
        # 生成HTML报告
        try:
            html_bf = BeautifulSoup(page, "lxml")
            body = html_bf.find("body")
            
            # 如果body不存在(可能是使用了备用的简单HTML)，创建一个新的HTML结构
            if not body:
                html_bf = BeautifulSoup("<html><head></head><body></body></html>", "lxml")
                body = html_bf.find("body")
                
            # 删除Save Config按钮
            save_buttons = html_bf.find_all("button")
            for button in save_buttons:
                if button.get_text() and "Save Config" in button.get_text():
                    button.decompose()
            
            # 禁用downloadCfg函数
            scripts = html_bf.find_all("script")
            for script in scripts:
                if script.string and "function downloadCfg" in script.string:
                    new_script = script.string.replace("function downloadCfg", "function disabled_downloadCfg")
                    script.string = new_script
            
            divs = html_bf.find_all("div")

            # 创建标题和报告内容区域
            title_div = html_bf.new_tag("div")
            title_div.attrs["class"] = "report-header"
            title_div.attrs["style"] = "max-width:800px; margin:0 auto; padding:0px;"

            # 添加报告标题
            title_h1 = html_bf.new_tag("h1")
            title_h1.attrs["style"] = "text-align:center; color:#333; margin-bottom:30px;"
            title_h1.string = f"{student[0][0]}的体质检测报告"
            title_div.append(title_h1)

            # 添加基本信息
            info_div = html_bf.new_tag("div")
            info_div.attrs["style"] = "margin-bottom:20px; padding:10px; background:#f5f5f5; border-radius:5px;"
            info_div.string = f"姓名：{student[0][0]}  |  性别：{student[0][1]}  |  年龄：{student[0][2]}岁  |  身高：{current_results[0][0]}cm  |  体重：{current_results[0][1]}kg"
            title_div.append(info_div)

            # 添加分析报告
            description_div = html_bf.new_tag("div")
            description_div.attrs["class"] = "report-content"
            description_div.attrs["style"] = "margin-bottom:40px;"
            
            # 添加报告小标题
            analysis_title = html_bf.new_tag("h2")
            analysis_title.attrs["style"] = "color:#2980b9; margin-bottom:10px;"
            analysis_title.string = "个人体能分析与建议"
            description_div.append(analysis_title)
            
            # 添加报告内容
            description_p = html_bf.new_tag("pre")
            description_p.attrs["style"] = "max-width:100%; white-space:pre-wrap; line-height:1.6; font-size:14px; font-family:Arial, sans-serif; margin:0; padding:10px; border-left:4px solid #2980b9; background-color:#f9f9f9;"
            description_p.string = answer
            description_div.append(description_p)
            
            title_div.append(description_div)
            body.insert(0, title_div)

            # 添加样式以隐藏Save Config按钮
            style_tag = html_bf.new_tag("style")
            style_tag.string = """
                body { min-height: 1200px; padding-bottom: 100px; }
                pre { white-space: pre-wrap; max-height: 1000px; overflow-y: auto; }
                button { display: none !important; }
            """
            html_bf.head.append(style_tag)

            html_new = str(html_bf)
            with open("./front/public/{}.html".format(student[0][3]), "w", encoding="utf-8") as file:
                file.write(html_new)
            
            print(f"成功生成报告: {student[0][3]}.html")
            return True
            
        except Exception as html_error:
            print(f"HTML生成失败: {str(html_error)}")
            raise html_error
            
    except Exception as e:
        print(f"合并操作失败: {e}")
        
        # 创建一个简单的错误报告页面
        error_html = f"""
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>报告生成失败</title>
            <style>
                body {{ font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }}
                .error-container {{ max-width: 800px; margin: 0 auto; padding: 20px; border: 1px solid #f56c6c; border-radius: 5px; }}
                h1 {{ color: #f56c6c; }}
                pre {{ background: #f8f8f8; padding: 10px; border-radius: 5px; overflow-x: auto; }}
            </style>
        </head>
        <body>
            <div class="error-container">
                <h1>报告生成失败</h1>
                <p>抱歉，在生成{student[0][0]}的体质检测报告时遇到了问题。</p>
                <p>错误信息: {str(e)}</p>
                <p>请联系系统管理员获取帮助。</p>
            </div>
        </body>
        </html>
        """
        
        try:
            with open(f"./front/public/{student[0][3]}.html", "w", encoding="utf-8") as file:
                file.write(error_html)
            print(f"已生成错误报告页面: {student[0][3]}.html")
        except Exception as write_error:
            print(f"无法创建错误报告页面: {write_error}")
            
        return False


# if __name__ == '__main__':
#     merge(student, physical_items, last_results, current_results, scoreReference, scores)
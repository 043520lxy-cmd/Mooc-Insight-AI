#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
评论词云生成脚本
根据过滤后的评论内容生成词云图
"""

import json
import os
import sys
import glob
import re
import jieba
import numpy as np
from PIL import Image
from wordcloud import WordCloud, STOPWORDS
import matplotlib.pyplot as plt
from collections import Counter
from db_utils import get_comments_from_db

# 确保输出目录存在
OUTPUT_DIR = 'wordcloud_images'
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

def find_data_directory():
    """简化的数据目录查找"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    data_path = os.path.join(script_dir, "data")
    if not os.path.exists(data_path):
        os.makedirs(data_path, exist_ok=True)
    return data_path

def find_filtered_data_directory():
    """简化的过滤数据目录查找"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    new_data_path = os.path.join(script_dir, "new_data")
    if not os.path.exists(new_data_path):
        os.makedirs(new_data_path, exist_ok=True)
    return new_data_path

# 使用找到的目录
DATA_DIR = find_data_directory()
FILTERED_DATA_DIR = find_filtered_data_directory()

# 中文停用词列表
STOPWORDS_CN = set([
    '的', '了', '和', '是', '就', '都', '而', '及', '与', '着',
    '或', '一个', '没有', '我们', '你们', '他们', '她们', '它们',
    '这个', '那个', '这些', '那些', '不是', '什么', '这样', '那样',
    '不会', '一些', '这种', '那种', '不能', '可以', '自己', '没有',
    '因为', '所以', '如果', '但是', '不过', '只是', '还是', '只有',
    '这里', '那里', '现在', '已经', '可能', '应该', '于是', '然后',
    '虽然', '因此', '其实', '一样', '如此', '只要', '不要', '一直',
    '其中', '一定', '从而', '所有', '但', '并', '很', '太', '非常',
    '越来越', '只', '也', '还', '又', '这', '那', '来', '去', '真',
    '实在', '其实', '居然', '竟然', '立刻', '马上', '立即', '才',
    '曾', '曾经', '已', '已经', '刚才', '刚刚', '正在', '将要',
    '将来', '肯定', '必须', '当然', '应该', '应当', '或许', '大概',
    '可能', '不', '没', '别', '无', '不要', '几乎', '差不多',
    '好', '多', '大', '小', '高', '低', '很多', '上', '下', '左', '右',
    '中', '点击', '能够', '表示', '不错', '比较', '问题', '啊', '哦', '嗯',
    '喔', '呢', '吧', '都是', '一下', '你好', '课程', '老师', '学习', '这么',
    '那么', '知道', '觉得', '认为', '有', '讲', '我', '对'
])

# 合并英文和中文停用词
STOPWORDS = STOPWORDS.union(STOPWORDS_CN)

def generate_wordcloud(text, output_path, max_words=100, width=800, height=400, background_color='white'):
    """
    生成词云图片
    
    Args:
        text: 文本内容
        output_path: 输出图片路径
        max_words: 最大词数
        width: 图片宽度
        height: 图片高度
        background_color: 背景颜色
    """
    # 设置字体路径，确保中文显示正常
    font_path = 'C:/Windows/Fonts/simhei.ttf'  # Windows默认黑体
    
    # 如果字体文件不存在，尝试其他常见中文字体
    if not os.path.exists(font_path):
        print(f"找不到字体文件: {font_path}，尝试其他字体...")
        possible_fonts = [
            'C:/Windows/Fonts/simkai.ttf',   # 楷体
            'C:/Windows/Fonts/simsun.ttc',   # 宋体
            'C:/Windows/Fonts/msyh.ttc',     # 微软雅黑
            'C:/Windows/Fonts/simfang.ttf',  # 仿宋
            '' # Ubuntu思源黑体加粗
            '/usr/share/fonts/truetype/wqy/wqy-microhei.ttc' # Ubuntu文泉驿微米黑字体
            '/usr/share/fonts/truetype/wqy/wqy-microhei.ttc',  # Linux文泉驿字体
            '/System/Library/Fonts/PingFang.ttc'  # macOS苹方字体
        ]
        
        for font in possible_fonts:
            if os.path.exists(font):
                font_path = font
                print(f"使用字体: {font_path}")
                break
    
    # 生成词云
    wordcloud = WordCloud(
        font_path=font_path,
        width=width, 
        height=height,
        background_color=background_color,
        max_words=max_words,
        contour_width=1,
        contour_color='steelblue',
        stopwords=STOPWORDS,
        random_state=42,
        collocations=False  # 避免重复词组
    )
    
    # 生成词云图
    wordcloud.generate(text)
    
    # 保存图片
    wordcloud.to_file(output_path)
    print(f"词云图已保存至: {output_path}")
    
    # 同时返回词频统计，用于JSON输出
    words = jieba.cut(text)
    word_counts = Counter(w for w in words if w not in STOPWORDS and len(w) > 1)
    top_words = word_counts.most_common(max_words)
    
    return top_words

def process_comments(course_id=None):
    """
    处理评论生成词云
    
    Args:
        course_id: 课程ID，如果为None则处理所有课程
    """
    if course_id:
        # 处理特定课程
        return process_single_course(course_id)
    else:
        # 处理所有课程（暂不支持，需要从数据库获取所有课程列表）
        print("暂不支持处理所有课程，请指定具体的课程ID")
        return None

def process_single_course(course_id, file_path=None):
    """
    处理单个课程的评论生成词云
    
    Args:
        course_id: 课程ID
        file_path: 过滤后评论文件路径（已废弃，保留兼容性）
        
    Returns:
        包含词频统计和图片路径的字典
    """
    try:
        # 从数据库读取评论数据
        comments = get_comments_from_db(int(course_id))
        
        if not comments:
            print(f"课程 {course_id} 没有评论数据")
            return None
        
        # 合并所有评论内容
        all_content = ' '.join([comment.get('content', '') for comment in comments])
        
        # 使用jieba分词
        seg_text = ' '.join(jieba.cut(all_content))
        
        # 生成词云图片名称
        image_name = f"wordcloud_{course_id}.png"
        
        # 生成词云图片路径和JSON路径
        image_path = os.path.join(OUTPUT_DIR, image_name)
        json_path = os.path.join(OUTPUT_DIR, f"wordcloud_{course_id}.json")
        
        # 生成词云
        word_counts = generate_wordcloud(seg_text, image_path)
        
        # 创建结果字典 - 使用相对路径记录图片位置，便于后端处理
        result = {
            'course_id': course_id,
            'total_comments': len(comments),
            'image_path': image_name,  # 只记录图片名称，不包含完整路径
            'word_counts': [{'word': word, 'count': count} for word, count in word_counts]
        }
        
        # 保存词频统计为JSON文件
        with open(json_path, 'w', encoding='utf8') as f:
            json.dump(result, f, ensure_ascii=False, indent=2)
        
        print(f"词频统计已保存至: {json_path}")
        print(f"词云图片已保存至: {image_path}")
        
        return result
    
    except Exception as e:
        print(f"处理课程 {course_id} 时出错: {e}")
        import traceback
        traceback.print_exc()
        return None

if __name__ == "__main__":
    # 如果有命令行参数，则作为课程ID处理
    if len(sys.argv) > 1:
        course_id = sys.argv[1]
        process_comments(course_id)
    else:
        # 处理所有课程
        process_comments()
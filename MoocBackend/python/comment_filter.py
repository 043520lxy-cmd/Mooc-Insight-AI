#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
评论数据预处理脚本
用于过滤无意义的评论，如纯数字、纯字母、数字+字母组合等
"""

import json
import os
import re
import glob
import sys

# 确保输出目录存在
OUTPUT_DIR = 'new_data'
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

def find_data_directory():
    """简化的数据目录查找"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    data_path = os.path.join(script_dir, "data")
    if not os.path.exists(data_path):
        os.makedirs(data_path, exist_ok=True)
    return data_path

# 使用找到的data目录
DATA_DIR = find_data_directory()

def filter_comments(file_path=None, course_id=None):
    """
    过滤评论数据，去除无意义的评论
    
    Args:
        file_path: 评论JSON文件路径，如果为None则使用course_id查找
        course_id: 课程ID，如果file_path为None，则使用course_id查找文件
        
    Returns:
        包含原始评论数量和过滤后评论数量的字典
    """
    result = {
        'original_count': 0,
        'filtered_count': 0,
        'ignored_count': 0
    }
    
    # 确定评论文件路径
    if file_path:
        input_path = file_path
    elif course_id:
        input_path = os.path.join(DATA_DIR, f"comments_{course_id}.json")
        if not os.path.exists(input_path):
            return result
    else:
        return result
    
    # 读取评论数据
    try:
        with open(input_path, 'r', encoding='utf8') as f:
            comments = json.load(f)
    except Exception as e:
        return result
    
    # 记录原始评论数量
    result['original_count'] = len(comments)
    
    # 过滤评论
    filtered_comments = []
    ignored_count = 0  # 记录被过滤掉的评论数量

    for comment in comments:
        content = comment.get('content', '')
        
        # 跳过没有内容的评论
        if not content:
            ignored_count += 1
            continue
            
        # 应用过滤规则
        should_filter = False
        
        # 规则1: 纯数字
        if re.fullmatch(r'\d+', content):
            should_filter = True
        
        # 规则2: 纯字母
        elif re.fullmatch(r'[a-zA-Z]+', content):
            should_filter = True
        
        # 规则3: 数字+字母组合（不包含中文或其他特殊字符）
        elif re.fullmatch(r'[a-zA-Z0-9]+', content):
            should_filter = True
        
        # 规则4: 长度太短（少于4个字符）
        elif len(content) < 4:
            should_filter = True
        
        # 规则5: 仅包含简单标点符号或特殊字符
        elif re.fullmatch(r'[\s\.\,\!\?\;\:\+\-\*\/\\\=\(\)\[\]\{\}\<\>\'\"\~\`\@\#\$\%\^\&\_\|]+', content):
            should_filter = True
        
        # 规则6: 过于简单的回复
        # 如：666, 哈哈哈, 可以, 不错, 厉害, 优秀 等
        elif len(content) < 10 and re.match(r'^[。！？～，、]+$|^(666|233|哈哈|呵呵|嗯嗯|哦哦|厉害|可以|不错|nb|牛逼|优秀|学习|支持)+[!！。？~]*$', content, re.IGNORECASE):
            should_filter = True
        
        # 如果没有触发任何过滤规则，则保留该评论
        if not should_filter:
            filtered_comments.append(comment)
        else:
            ignored_count += 1
    
    # 记录过滤后的评论数量和过滤掉的评论数量
    result['filtered_count'] = len(filtered_comments)
    result['ignored_count'] = ignored_count
    
    # 确定输出文件路径
    if course_id:
        output_path = os.path.join(OUTPUT_DIR, f"comments_{course_id}_filtered.json")
    else:
        base_name = os.path.basename(input_path)
        name_without_ext = os.path.splitext(base_name)[0]
        output_path = os.path.join(OUTPUT_DIR, f"{name_without_ext}_filtered.json")
    
    # 保存过滤后的评论
    try:
        with open(output_path, 'w', encoding='utf8') as f:
            json.dump(filtered_comments, f, ensure_ascii=False, indent=2)
        
        # 同时保存过滤结果统计信息
        stats_path = os.path.join(OUTPUT_DIR, f"filter_stats_{course_id}.json")
        with open(stats_path, 'w', encoding='utf8') as f:
            json.dump(result, f, ensure_ascii=False, indent=2)
    except Exception as e:
        pass
    
    return result

def process_all_courses():
    """处理所有课程的评论数据"""
    all_stats = {}
    
    # 获取所有评论文件
    pattern = os.path.join(DATA_DIR, "comments_*.json")
    comment_files = glob.glob(pattern)
    
    for file_path in comment_files:
        # 从文件名中提取课程ID
        file_name = os.path.basename(file_path)
        course_id = file_name.replace('comments_', '').replace('.json', '')
        
        # 过滤当前课程的评论
        stats = filter_comments(file_path)
        
        # 存储结果
        all_stats[course_id] = stats
    
    # 保存所有课程的过滤统计
    summary_path = os.path.join(OUTPUT_DIR, 'filter_stats_all.json')
    with open(summary_path, 'w', encoding='utf8') as f:
        json.dump(all_stats, f, ensure_ascii=False, indent=2)
    
    return all_stats

if __name__ == "__main__":
    # 如果有命令行参数，则作为课程ID处理
    if len(sys.argv) > 1:
        course_id = sys.argv[1]
        filter_comments(course_id=course_id)
    else:
        # 处理所有课程
        process_all_courses()
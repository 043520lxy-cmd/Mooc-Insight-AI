#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
评论情感分析脚本
使用百度智能云平台的情感分析API对评论进行情感分析
"""

import json
import os
import sys
import glob
import requests
import time
import traceback
import re
from tqdm import tqdm
import pandas as pd
from db_utils import get_comments_from_db

# 确保输出目录存在 - 修改为相对于脚本所在位置的路径
SCRIPT_DIR = os.path.dirname(os.path.abspath(__file__))
OUTPUT_DIR = os.path.join(SCRIPT_DIR, 'sentiment_analysis')
if not os.path.exists(OUTPUT_DIR):
    try:
        os.makedirs(OUTPUT_DIR)
        print(f"创建输出目录成功: {OUTPUT_DIR}")
    except Exception as e:
        print(f"创建输出目录失败: {e}")

def find_data_directory():
    """简化的数据目录查找"""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    data_path = os.path.join(script_dir, "data")
    if not os.path.exists(data_path):
        os.makedirs(data_path, exist_ok=True)
    return data_path

def filter_comments_for_sentiment(comments_data):
    """
    过滤评论数据，去除无意义的评论
    
    Args:
        comments_data: 评论数据列表
        
    Returns:
        包含过滤后评论和统计信息的字典
    """
    result = {
        'original_count': len(comments_data),
        'filtered_comments': [],
        'filtered_count': 0,
        'ignored_count': 0
    }
    
    # 过滤评论
    filtered_comments = []
    ignored_count = 0  # 记录被过滤掉的评论数量

    for comment in comments_data:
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
    result['filtered_comments'] = filtered_comments
    result['filtered_count'] = len(filtered_comments)
    result['ignored_count'] = ignored_count
    
    return result

def analyze_sentiment(text, access_token):
    """
    调用百度API分析文本情感
    
    Args:
        text: 要分析的文本内容
        access_token: 访问令牌
        
    Returns:
        sentiment: 情感分析结果
    """
    # 直接使用固定的access_token进行请求
    url = f"https://aip.baidubce.com/rpc/2.0/nlp/v1/sentiment_classify?access_token={access_token}"
    
    # API请求参数，按照百度API文档要求格式化
    payload = {
        "text": text
    }
    
    headers = {
        'Content-Type': 'application/json'
    }
    
    try:
        response = requests.post(url, headers=headers, json=payload)
        response.raise_for_status()
        result = response.json()
        
        # 打印API返回结果用于调试
        if len(text) <= 30:
            print(f"分析文本 '{text}' 的结果: {result}")
        else:
            print(f"分析文本 '{text[:30]}...' 的结果: {result}")
        
        # 默认情感结果
        sentiment = {
            "sentiment": 1,  # 默认为中性(1)
            "confidence": 0,
            "positive_prob": 0,
            "negative_prob": 0
        }
        
        # 检查API返回是否包含必要的结果字段
        if "items" in result and len(result["items"]) > 0:
            item = result["items"][0]
            sentiment = {
                "sentiment": item["sentiment"],      # 0:负向，1:中性，2:正向
                "confidence": item["confidence"],    # 分类置信度
                "positive_prob": item["positive_prob"],  # 积极类别概率
                "negative_prob": item["negative_prob"]   # 消极类别概率
            }
        elif "error_code" in result:
            print(f"API返回错误: {result}")
            return None
        
        return sentiment
    except Exception as e:
        print(f"情感分析请求失败: {e}")
        traceback.print_exc()
        return None

def main():
    try:
        # 获取命令行参数
        if len(sys.argv) < 2:
            print("用法: python comment_sentiment_analysis.py <course_id>")
            return
        
        course_id = sys.argv[1]
        
        # 使用固定的access_token
        # token 有效期为一个月
        access_token = "24.0b55dc221b62f441b664adf2c9eb972e.2592000.1778939583.282335-118840738"

        # 从数据库读取评论数据
        print(f"从数据库读取课程 {course_id} 的评论数据...")
        comments_data = get_comments_from_db(int(course_id))
        
        if not comments_data:
            # 创建一个模拟结果文件，避免Java后端报错com
            sentiment_results = {
                "course_id": int(course_id),
                "total_comments": 0,
                "filtered_comments_count": 0,
                "ignored_comments_count": 0,
                "sentiment_distribution": {
                    "positive": 0,
                    "neutral": 0,
                    "negative": 0
                },
                "avg_sentiment_score": 0.0,
                "detailed_results": [],
                "error": f"数据库中找不到课程 {course_id} 的评论数据"
            }
            
            # 保存模拟结果
            script_dir = os.path.dirname(os.path.abspath(__file__))
            sentiment_analysis_dir = os.path.join(script_dir, "sentiment_analysis")
            os.makedirs(sentiment_analysis_dir, exist_ok=True)
            
            output_file = os.path.join(sentiment_analysis_dir, f"sentiment_analysis_{course_id}.json")
            with open(output_file, 'w', encoding='utf-8') as f:
                json.dump(sentiment_results, f, ensure_ascii=False, indent=2)
            
            print(f"已创建模拟结果文件: {output_file}")
            return
        
        print(f"共读取{len(comments_data)}条评论")
        
        # 过滤评论数据
        print("开始过滤无意义评论...")
        filter_result = filter_comments_for_sentiment(comments_data)
        
        print(f"过滤结果: 原始评论{filter_result['original_count']}条, "
              f"过滤后{filter_result['filtered_count']}条, "
              f"过滤掉{filter_result['ignored_count']}条无意义评论")
        
        # 准备情感分析结果
        sentiment_results = {
            "course_id": int(course_id),
            "total_comments": len(comments_data),
            "filtered_comments_count": filter_result['filtered_count'],
            "ignored_comments_count": filter_result['ignored_count'],
            "sentiment_distribution": {
                "positive": 0,  # 情感值为2
                "neutral": 0,   # 情感值为1
                "negative": 0   # 情感值为0
            },
            "avg_sentiment_score": 0.0,
            "detailed_results": []
        }
        
        # 使用过滤后的评论进行情感分析
        comments_to_analyze = filter_result['filtered_comments']
        print(f"准备对过滤后的评论进行情感分析，共 {len(comments_to_analyze)} 条")
        
        # 如果没有评论，直接返回空结果
        if len(comments_to_analyze) == 0:
            print("没有评论数据可供分析")
            
            # 保存分析结果
            script_dir = os.path.dirname(os.path.abspath(__file__))
            sentiment_analysis_dir = os.path.join(script_dir, "sentiment_analysis")
            os.makedirs(sentiment_analysis_dir, exist_ok=True)
            
            output_file = os.path.join(sentiment_analysis_dir, f"sentiment_analysis_{course_id}.json")
            with open(output_file, 'w', encoding='utf-8') as f:
                json.dump(sentiment_results, f, ensure_ascii=False, indent=2)
            
            print(f"结果已保存到: {output_file}")
            return sentiment_results
        
        # 累计情感分数
        total_positive_prob = 0.0
        successful_analyses = 0
        
        # 对每条评论进行情感分析
        print(f"开始对{len(comments_to_analyze)}条评论进行情感分析...")
        for comment in tqdm(comments_to_analyze):
            # 提取评论内容
            content = comment.get('content', '')
            if not content:
                continue
                
            # 调用百度API分析情感
            sentiment = analyze_sentiment(content, access_token)
            if not sentiment:
                continue
                
            # 更新情感分布统计
            sentiment_value = sentiment["sentiment"]
            if sentiment_value == 0:
                sentiment_results["sentiment_distribution"]["negative"] += 1
            elif sentiment_value == 1:
                sentiment_results["sentiment_distribution"]["neutral"] += 1
            elif sentiment_value == 2:
                sentiment_results["sentiment_distribution"]["positive"] += 1
                
            # 累加正向概率作为情感得分
            total_positive_prob += sentiment["positive_prob"]
            successful_analyses += 1
            
            # 保存详细结果
            sentiment_results["detailed_results"].append({
                "comment_id": comment.get("id", 0),
                "content": content,
                "sentiment_value": sentiment_value,
                "confidence": sentiment["confidence"],
                "positive_prob": sentiment["positive_prob"],
                "negative_prob": sentiment["negative_prob"]
            })

            time.sleep(1)
            # # 每10个请求休息1秒，避免API限流
            # if successful_analyses % 10 == 0:
            #     time.sleep(1)
        
        # 计算平均正向概率
        if successful_analyses > 0:
            sentiment_results["avg_sentiment_score"] = total_positive_prob / successful_analyses
        
        # 保存分析结果
        script_dir = os.path.dirname(os.path.abspath(__file__))
        sentiment_analysis_dir = os.path.join(script_dir, "sentiment_analysis")
        os.makedirs(sentiment_analysis_dir, exist_ok=True)
        
        output_file = os.path.join(sentiment_analysis_dir, f"sentiment_analysis_{course_id}.json")
        
        print(f"保存结果到文件: {output_file}")
        
        with open(output_file, 'w', encoding='utf-8') as f:
            json.dump(sentiment_results, f, ensure_ascii=False, indent=2)
        
        print(f"情感分析完成，分析了{successful_analyses}条评论，结果已保存到: {output_file}")
        print(f"情感分布: 正向({sentiment_results['sentiment_distribution']['positive']}), "
              f"中性({sentiment_results['sentiment_distribution']['neutral']}), "
              f"负向({sentiment_results['sentiment_distribution']['negative']})")
        print(f"平均情感得分: {sentiment_results['avg_sentiment_score']:.4f}")
        
        # 打印输出文件是否存在
        if os.path.exists(output_file):
            print(f"确认结果文件已成功创建: {output_file}")
        else:
            print(f"警告: 结果文件创建失败: {output_file}")
        
        return sentiment_results
    
    except Exception as e:
        print(f"程序执行过程中发生错误: {e}")
        traceback.print_exc()
        
        # 创建一个错误结果文件
        try:
            sentiment_results = {
                "course_id": int(course_id) if 'course_id' in locals() else 0,
                "total_comments": 0,
                "sentiment_distribution": {
                    "positive": 0,
                    "neutral": 0,
                    "negative": 0
                },
                "avg_sentiment_score": 0.0,
                "detailed_results": [],
                "error": f"执行过程中发生错误: {str(e)}"
            }
            
            # 保存错误结果
            script_dir = os.path.dirname(os.path.abspath(__file__))
            sentiment_analysis_dir = os.path.join(script_dir, "sentiment_analysis")
            os.makedirs(sentiment_analysis_dir, exist_ok=True)
            
            output_file = os.path.join(sentiment_analysis_dir, f"sentiment_analysis_{course_id if 'course_id' in locals() else 'error'}.json")
            with open(output_file, 'w', encoding='utf-8') as f:
                json.dump(sentiment_results, f, ensure_ascii=False, indent=2)
            
            print(f"已创建错误结果文件: {output_file}")
        except Exception as e2:
            print(f"创建错误结果文件时发生错误: {e2}")
            traceback.print_exc()

if __name__ == "__main__":
    main()
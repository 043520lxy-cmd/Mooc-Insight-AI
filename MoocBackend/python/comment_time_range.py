import json
import os
import sys
import glob
from datetime import datetime

import pandas as pd

# 确保输出目录存在
OUTPUT_DIR = 'comment_time_analysis'
if not os.path.exists(OUTPUT_DIR):
    os.makedirs(OUTPUT_DIR)

# 简化的数据目录配置
DATA_DIR = "data"
if not os.path.exists(DATA_DIR):
    os.makedirs(DATA_DIR, exist_ok=True)

def analyze_comment_time_distribution(file_path=None, course_id=None):
    """
    分析评论时间分布，只分析每小时的评论数量，并计算评论平均分
    
    Args:
        file_path: 评论JSON文件路径，如果为None则分析所有课程
        course_id: 课程ID，如果file_path为None但course_id不为None，则只分析该课程
        
    Returns:
        一个字典，包含时间分布数据
    """
    result = {
        'hourly': {str(i): 0 for i in range(24)},  # 按小时统计
        'total_comments': 0,
        'avg_rating': 0  # 添加评论平均分字段
    }
    
    if file_path:
        # 分析单个文件
        file_paths = [file_path]
    elif course_id:
        # 查找特定课程的评论文件
        pattern = os.path.join(DATA_DIR, f"comments_{course_id}.json")
        file_paths = glob.glob(pattern)
        if not file_paths:
            print(f"找不到课程ID为 {course_id} 的评论文件，查找路径: {pattern}")
            return result
        print(f"找到课程 {course_id} 的评论文件: {file_paths}")
    else:
        # 分析所有评论文件
        pattern = os.path.join(DATA_DIR, "comments_*.json")
        file_paths = glob.glob(pattern)
        print(f"找到 {len(file_paths)} 个评论文件")
    
    all_comments = []
    
    for path in file_paths:
        try:
            print(f"正在处理文件: {path}")
            with open(path, 'r', encoding='utf8') as f:
                comments = json.load(f)
                print(f"  - 文件中包含 {len(comments)} 条评论")
                all_comments.extend(comments)
        except Exception as e:
            print(f"处理文件 {path} 时出错: {e}")
            continue
    
    if not all_comments:
        print("没有找到任何评论数据")
        return result
    
    # 转换为DataFrame
    df = pd.DataFrame(all_comments)
    print(f"加载了总计 {len(df)} 条评论")
    
    # 检查DataFrame的列
    print(f"评论数据中的列: {df.columns.tolist()}")
    
    # 确保有评论时间字段
    if 'time' not in df.columns and 'commentTime' in df.columns:
        df['time'] = df['commentTime']
        print("使用'commentTime'字段作为评论时间")
    
    # 将评论时间转换为datetime类型
    df['time'] = pd.to_datetime(df['time'], errors='coerce')
    
    # 去除无效时间
    df = df.dropna(subset=['time'])
    print(f"有效时间的评论数量: {len(df)}")
    
    # 更新总评论数
    result['total_comments'] = len(df)
    
    # 计算评论平均分
    try:
        if 'mark' in df.columns:
            print(f"评论数据中存在'mark'字段")
            # 检查mark字段的数据类型和值
            print(f"mark字段类型: {df['mark'].dtype}")
            print(f"mark字段值示例: {df['mark'].head(10).tolist()}")
            
            # 将mark字段转换为数值类型，无法转换的设为NaN
            df['mark'] = pd.to_numeric(df['mark'], errors='coerce')
            
            # 检查转换后的数据
            print(f"转换后mark字段中非NaN的值数量: {df['mark'].count()}")
            
            # 只保留有效评分（数值且在0-5分范围内）
            valid_marks = df['mark'][(df['mark'] >= 0) & (df['mark'] <= 5)].dropna()
            
            print(f"有效评分数量: {len(valid_marks)}")
            if len(valid_marks) > 0:
                print(f"有效评分的值范围: {valid_marks.min()} - {valid_marks.max()}")
                
                # 计算平均分并四舍五入到一位小数
                avg_rating = round(float(valid_marks.mean()), 1)
                result['avg_rating'] = avg_rating
                print(f"计算得到评论平均分: {avg_rating}，有效评分数量: {len(valid_marks)}")
            else:
                print("没有找到有效的评分数据")
                result['avg_rating'] = 0.0
        else:
            print("评论数据中没有'mark'字段")
            result['avg_rating'] = 0.0
    except Exception as e:
        print(f"计算平均分时出错: {e}")
        import traceback
        traceback.print_exc()
        result['avg_rating'] = 0.0
    
    # 只提取小时特征
    df['hour'] = df['time'].dt.hour
    
    # 按小时统计
    hour_counts = df['hour'].value_counts().sort_index()
    for hour, count in hour_counts.items():
        result['hourly'][str(hour)] = int(count)
    
    return result

def analyze_all_courses():
    """分析所有课程的评论时间分布，并保存结果"""
    all_results = {}
    
    # 获取所有评论文件
    pattern = os.path.join(DATA_DIR, "comments_*.json")
    comment_files = glob.glob(pattern)
    print(f"找到 {len(comment_files)} 个评论文件")
    
    for file_path in comment_files:
        # 从文件名中提取课程ID
        file_name = os.path.basename(file_path)
        course_id = file_name.replace('comments_', '').replace('.json', '')
        
        print(f"正在分析课程 {course_id} 的评论时间分布...")
        
        # 分析当前课程
        result = analyze_comment_time_distribution(file_path)
        
        # 存储结果
        all_results[course_id] = result
        
        # 保存单个课程的结果
        output_path = os.path.join(OUTPUT_DIR, f'time_analysis_{course_id}.json')
        with open(output_path, 'w', encoding='utf8') as f:
            json.dump(result, f, ensure_ascii=False, indent=2)
        
        print(f"课程 {course_id} 的评论时间分析已保存至 {output_path}")
    
    # 保存所有课程的汇总结果
    summary_path = os.path.join(OUTPUT_DIR, 'time_analysis_all.json')
    with open(summary_path, 'w', encoding='utf8') as f:
        json.dump(all_results, f, ensure_ascii=False, indent=2)
    
    print(f"所有课程的评论时间分析已保存至 {summary_path}")
    return all_results

if __name__ == "__main__":
    # 如果有命令行参数，则作为课程ID处理
    if len(sys.argv) > 1:
        course_id = sys.argv[1]
        result = analyze_comment_time_distribution(course_id=course_id)
        
        # 保存结果
        output_path = os.path.join(OUTPUT_DIR, f'time_analysis_{course_id}.json')
        with open(output_path, 'w', encoding='utf8') as f:
            json.dump(result, f, ensure_ascii=False, indent=2)
    else:
        # 分析所有课程
        analyze_all_courses()

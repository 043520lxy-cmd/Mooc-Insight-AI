#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
数据库工具模块
提供MySQL数据库连接和评论数据读取功能
"""

import mysql.connector
import json
import os
import sys
from typing import List, Dict, Any

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '114289',
    'database': 'mooc_db',
    'charset': 'utf8mb4'
}

def get_db_connection():
    """
    获取数据库连接
    
    Returns:
        mysql.connector.connection: 数据库连接对象
    """
    try:
        connection = mysql.connector.connect(**DB_CONFIG)
        return connection
    except mysql.connector.Error as e:
        print(f"数据库连接失败: {e}")
        return None

def get_comments_from_db(course_id: int) -> List[Dict[str, Any]]:
    """
    从数据库获取指定课程的评论数据
    
    Args:
        course_id: 课程ID
        
    Returns:
        List[Dict]: 评论数据列表
    """
    connection = get_db_connection()
    if not connection:
        return []
    
    try:
        cursor = connection.cursor(dictionary=True)
        
        # 检查评论表是否存在
        table_name = f"comment_course_{course_id}"
        check_table_sql = """
            SELECT COUNT(*) as count FROM information_schema.tables 
            WHERE table_schema = %s AND table_name = %s
        """
        cursor.execute(check_table_sql, (DB_CONFIG['database'], table_name))
        table_exists = cursor.fetchone()['count'] > 0
        
        if not table_exists:
            print(f"评论表 {table_name} 不存在")
            return []
        
        # 查询评论数据
        query_sql = f"""
            SELECT comment_id, course_id, commenter_id, user_nickName, 
                   context as content, mark, agree_count, comment_time, 
                   create_time
            FROM {table_name}
            ORDER BY comment_time DESC
        """
        
        cursor.execute(query_sql)
        comments = cursor.fetchall()
        
        # 转换数据格式，确保与原有JSON格式兼容
        formatted_comments = []
        for comment in comments:
            formatted_comment = {
                'id': comment['comment_id'],
                'course_id': comment['course_id'],
                'commenter_id': comment['commenter_id'],
                'user_nickName': comment['user_nickName'],
                'content': comment['content'] or '',  # 确保content不为None
                'mark': comment['mark'],
                'agree_count': comment['agree_count'],
                'comment_time': comment['comment_time'].isoformat() if comment['comment_time'] else None,
                'create_time': comment['create_time'].isoformat() if comment['create_time'] else None
            }
            formatted_comments.append(formatted_comment)
        
        print(f"从数据库读取到 {len(formatted_comments)} 条评论")
        return formatted_comments
        
    except mysql.connector.Error as e:
        print(f"查询评论数据失败: {e}")
        return []
    finally:
        if connection.is_connected():
            cursor.close()
            connection.close()

def test_db_connection():
    """
    测试数据库连接
    """
    connection = get_db_connection()
    if connection:
        print("数据库连接成功")
        connection.close()
        return True
    else:
        print("数据库连接失败")
        return False

if __name__ == "__main__":
    # 测试数据库连接
    if len(sys.argv) > 1:
        course_id = int(sys.argv[1])
        comments = get_comments_from_db(course_id)
        print(f"课程 {course_id} 共有 {len(comments)} 条评论")
        if comments:
            print("示例评论:")
            for i, comment in enumerate(comments[:3]):
                print(f"  {i+1}. {comment['content'][:50]}...")
    else:
        test_db_connection()
#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
获取课程评论并存储到MySQL数据库（分表存储）
基于get_comments.py修改，支持按课程ID分表存储到MySQL
"""

import requests
import json
import time
import random
import os
import sys
import threading
import concurrent.futures
import pymysql
import datetime

# 线程安全的打印函数
print_lock = threading.Lock()

def safe_print(message):
    """线程安全的打印函数"""
    with print_lock:
        print(f"[{time.strftime('%H:%M:%S')}] {message}")
        sys.stdout.flush()

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'port': 3306,
    'user': 'root',
    'password': '114289',
    'database': 'mooc_db',
    'charset': 'utf8mb4'
}

class DatabaseManager:
    """数据库管理类"""
    
    def __init__(self, config):
        self.config = config
        self.connection = None
        self.connect()
    
    def connect(self):
        """连接数据库"""
        try:
            self.connection = pymysql.connect(**self.config)
            safe_print("数据库连接成功")
        except Exception as e:
            safe_print(f"数据库连接失败: {e}")
            raise
    
    def ensure_connection(self):
        """确保数据库连接有效"""
        try:
            self.connection.ping(reconnect=True)
        except Exception as e:
            safe_print(f"数据库连接断开，尝试重连: {e}")
            self.connect()
    
    def create_comment_table(self, course_id):
        """为指定课程创建评论表"""
        table_name = f"comment_course_{course_id}"
        
        try:
            self.ensure_connection()
            with self.connection.cursor() as cursor:
                # 检查表是否已存在
                cursor.execute(
                    "SELECT COUNT(*) FROM information_schema.tables "
                    "WHERE table_schema = %s AND table_name = %s",
                    (self.config['database'], table_name)
                )
                
                if cursor.fetchone()[0] == 0:
                    # 创建表
                    create_sql = f"""
                    CREATE TABLE {table_name} (
                        id INT AUTO_INCREMENT PRIMARY KEY COMMENT '数据库自增ID',
                        comment_id BIGINT COMMENT '真实评论ID',
                        course_id INT NOT NULL DEFAULT {course_id} COMMENT '所属课程ID（固定值）',
                        commenter_id BIGINT COMMENT '评论者ID',
                        user_nickName VARCHAR(100) COMMENT '用户昵称',
                        context TEXT COMMENT '评论内容',
                        mark INT COMMENT '评论评分',
                        agree_count INT DEFAULT 0 COMMENT '点赞人数',
                        comment_time DATETIME COMMENT '评论时间',
                        create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '数据爬取时间',
                        updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '数据更新时间',
                        UNIQUE KEY uk_comment_id (comment_id),
                        INDEX idx_comment_time (comment_time),
                        INDEX idx_commenter_id (commenter_id),
                        INDEX idx_mark (mark)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='课程{course_id}评论表'
                    """
                    
                    cursor.execute(create_sql)
                    
                    # 注册到管理表
                    cursor.execute(
                        "INSERT INTO comment_table_registry (course_id, table_name, comment_count) "
                        "VALUES (%s, %s, %s) ON DUPLICATE KEY UPDATE "
                        "table_name = VALUES(table_name), updated_at = CURRENT_TIMESTAMP",
                        (course_id, table_name, 0)
                    )
                    
                    self.connection.commit()
                    safe_print(f"创建评论表: {table_name}")
                else:
                    safe_print(f"评论表已存在: {table_name}")
                    
        except Exception as e:
            safe_print(f"创建评论表失败: {e}")
            self.connection.rollback()
            raise
    
    def save_comments(self, course_id, comments):
        """保存评论到数据库"""
        if not comments:
            safe_print(f"课程 {course_id} 没有评论数据")
            return 0
        
        table_name = f"comment_course_{course_id}"
        
        try:
            self.ensure_connection()
            
            # 确保表存在
            self.create_comment_table(course_id)
            
            # 清空现有数据（重新同步）
            with self.connection.cursor() as cursor:
                cursor.execute(f"DELETE FROM {table_name}")
                safe_print(f"清空表 {table_name} 的现有数据")
            
            # 批量插入评论
            insert_sql = f"""
            INSERT INTO {table_name} 
            (comment_id, course_id, commenter_id, user_nickName, context, mark, agree_count, comment_time)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
            """
            
            comment_data = []
            for comment in comments:
                # 处理评论时间 - comment_time已经是格式化的字符串
                comment_time = comment.get('comment_time')
                if not comment_time:
                    comment_time = None
                
                comment_data.append((
                    comment.get('comment_id'),
                    course_id,
                    comment.get('commenter_id'),
                    comment.get('user_nickName', ''),
                    comment.get('context', ''),
                    comment.get('mark'),
                    comment.get('agree_count', 0),
                    comment_time
                ))
            
            with self.connection.cursor() as cursor:
                cursor.executemany(insert_sql, comment_data)
                
                # 更新注册表中的评论数量
                cursor.execute(
                    "UPDATE comment_table_registry SET comment_count = %s, updated_at = CURRENT_TIMESTAMP "
                    "WHERE course_id = %s",
                    (len(comments), course_id)
                )
                
                self.connection.commit()
                safe_print(f"成功保存 {len(comments)} 条评论到表 {table_name}")
                
            return len(comments)
            
        except Exception as e:
            safe_print(f"保存评论到数据库失败: {e}")
            self.connection.rollback()
            return 0
    
    def close(self):
        """关闭数据库连接"""
        if self.connection:
            self.connection.close()
            safe_print("数据库连接已关闭")

# SafeCommentsContainer类已移除，因为数据直接存储到MySQL数据库中

# 获取CSRF令牌
def get_csrf_token():
    """获取CSRF令牌"""
    try:
        response = requests.get('https://www.icourse163.org/', timeout=10)
        if response.status_code == 200:
            # 从响应中提取CSRF令牌（这里需要根据实际情况调整）
            return "fab119d583f44bf4819ea977800a7205"  # 使用固定的CSRF令牌
        return None
    except Exception as e:
        safe_print(f"获取CSRF令牌失败: {e}")
        return "fab119d583f44bf4819ea977800a7205"  # 使用默认值

# 获取课程评论
def get_course_comments(course_id, course_url, max_retries=3):
    """获取指定课程的所有评论"""
    
    # 创建会话
    session = requests.Session()
    
    # 首先访问课程页面获取会话和CSRF令牌
    try:
        safe_print(f"正在访问课程页面获取会话: {course_url}")
        headers = {
            "accept": "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8",
            "user-agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
        }
        
        response = session.get(course_url, headers=headers, timeout=15)
        response.raise_for_status()
        
        # 获取CSRF令牌
        csrf_token = session.cookies.get('NTESSTUDYSI')
        if not csrf_token:
            # 尝试从页面内容中提取
            import re
            match = re.search(r'csrfKey[\'"]\s*:\s*[\'"]([^\'"]+)[\'"]', response.text)
            if match:
                csrf_token = match.group(1)
            else:
                csrf_token = "fab119d583f44bf4819ea977800a7205"  # 备用令牌
        
        safe_print(f"获取到CSRF令牌: {csrf_token}")
        safe_print(f"会话Cookies: {dict(session.cookies)}")
        
    except Exception as e:
        safe_print(f"访问课程页面失败: {e}")
        return []
    
    # 评论API URL - 使用正确的评论接口
    comment_url = 'https://www.icourse163.org/web/j/mocCourseV2RpcBean.getCourseEvaluatePaginationByCourseIdOrTermId.rpc'
    
    # 更新请求头
    api_headers = {
        "accept": "*/*",
        "content-type": "application/x-www-form-urlencoded",
        "user-agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36",
        "referer": course_url,
        "origin": "https://www.icourse163.org"
    }
    
    # 首先获取评论总数和页数
    params = {
        'courseId': course_id,
        'pageIndex': 1,
        'pageSize': 20,
        'orderBy': 1
    }
    
    try:
        safe_print(f"使用CSRF令牌: {csrf_token}")
        api_url = f"{comment_url}?csrfKey={csrf_token}"
        safe_print(f"请求URL: {api_url}")
        safe_print(f"请求参数: {params}")
        
        response = session.post(api_url, data=params, headers=api_headers, timeout=15)
        response.raise_for_status()
        
        safe_print(f"响应状态码: {response.status_code}")
        safe_print(f"响应内容前200字符: {response.text[:200]}")
        
        # 解析JSON响应
        data = response.json()
        
        # 检查API响应结构
        if 'result' not in data:
            safe_print(f"API响应中没有result字段: {data}")
            return []
            
        if 'query' not in data['result']:
            safe_print(f"API响应result中没有query字段: {data['result']}")
            return []
        
        total = data['result']['query'].get('totleCount', 0)
        if total == 0:
            safe_print(f"课程 {course_id} 没有评论")
            return []
        
        # 计算页数
        page_size = 20
        pages = (total + page_size - 1) // page_size  # 移除页数限制，实现全量爬取
        safe_print(f"课程 {course_id} 共有 {total} 条评论，{pages} 页")
        
    except Exception as e:
        safe_print(f"获取课程 {course_id} 评论信息时出错: {e}")
        import traceback
        safe_print(f"详细错误信息: {traceback.format_exc()}")
        return []
    
    # 获取所有页面的评论
    comments = []
    
    def fetch_page(page_num):
        """获取指定页面的评论"""
        for retry in range(max_retries):
            try:
                # 构建请求数据
                page_params = {
                    'courseId': course_id,
                    'pageIndex': page_num,
                    'pageSize': 20,
                    'orderBy': 1
                }
                
                api_url = f"{comment_url}?csrfKey={csrf_token}"
                response = session.post(api_url, data=page_params, headers=api_headers, timeout=15)
                
                if response.status_code == 200:
                    # 解析JSON响应
                    data = response.json()
                    page_comments = parse_comments_response(data)
                    safe_print(f"第 {page_num} 页获取到 {len(page_comments)} 条评论")
                    return page_comments
                else:
                    safe_print(f"第 {page_num} 页请求失败，状态码: {response.status_code}")
                    
            except Exception as e:
                safe_print(f"获取第 {page_num} 页评论时出错 (重试 {retry + 1}/{max_retries}): {e}")
                if retry < max_retries - 1:
                    time.sleep(random.uniform(1, 3))
        
        return []
    
    # 使用线程池并发获取所有页面
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as executor:
        futures = [executor.submit(fetch_page, page) for page in range(1, pages + 1)]
        
        # 收集所有结果
        for future in concurrent.futures.as_completed(futures):
            try:
                page_comments = future.result()
                comments.extend(page_comments)
            except Exception as e:
                safe_print(f"处理评论结果时出错: {e}")
    
    safe_print(f"课程 {course_id} 评论获取完成，总共 {len(comments)} 条评论")
    return comments

def parse_comments_response(response_data):
    """解析评论API响应，提取评论数据"""
    comments = []
    try:
        # 解析JSON格式的响应
        if isinstance(response_data, str):
            import json
            data = json.loads(response_data)
        else:
            data = response_data
        
        # 检查响应结构
        if 'result' not in data:
            safe_print(f"警告: API响应结构异常")
            return []
        
        # 提取评论列表
        comment_list = data['result'].get('list', [])
        
        for item in comment_list:
            try:
                # 尝试多个可能的时间字段
                comment_time = None
                time_fields = ['gmtModified', 'gmtCreate', 'createTime', 'commentTime', 'time']
                
                for field in time_fields:
                    if item.get(field):
                        try:
                            timestamp = int(item[field])
                            # 如果是毫秒时间戳，转换为秒
                            if timestamp > 10000000000:  # 大于10位数，可能是毫秒
                                timestamp = timestamp / 1000
                            comment_time = datetime.datetime.fromtimestamp(timestamp)
                            break
                        except:
                            continue
                
                # 如果没有找到有效时间，使用当前时间
                if not comment_time:
                    comment_time = datetime.datetime.now()
                
                comment = {
                    'comment_id': item.get('id', 0),
                    'commenter_id': item.get('commentorId', 0),
                    'user_nickName': item.get('userNickName', '匿名用户'),
                    'context': item.get('content', ''),
                    'mark': item.get('mark', 5),
                    'agree_count': item.get('agreeCount', 0),
                    'comment_time': comment_time.strftime('%Y-%m-%d %H:%M:%S')
                }
                comments.append(comment)
            except Exception as e:
                safe_print(f"解析单条评论失败: {e}")
                continue
        
        return comments
        
    except Exception as e:
        safe_print(f"解析评论响应时出错: {e}")
        return []

# 处理单个课程的评论，并保存到数据库
def process_course_comments(course, db_manager):
    cid = course['course_id']
    url = course['course_url']
    name = course['course_name']
    
    safe_print(f"获取课程评论: {cid} - {name}")
    comments = get_course_comments(cid, url)
    
    # 保存到数据库
    try:
        saved_count = db_manager.save_comments(cid, comments)
        return saved_count
    except Exception as e:
        safe_print(f"保存评论数据失败: {e}")
        return 0

def main():
    safe_print("评论获取脚本开始执行（MySQL版本）...")
    
    # 初始化数据库管理器
    try:
        db_manager = DatabaseManager(DB_CONFIG)
    except Exception as e:
        safe_print(f"数据库初始化失败: {e}")
        sys.exit(1)
    
    # 获取脚本所在的绝对路径
    script_dir = os.path.dirname(os.path.abspath(__file__))
    data_dir = os.path.join(script_dir, "data")
    
    # 解析命令行参数
    courseId = None
    if len(sys.argv) > 1:
        # 检查是否使用 --course-id 参数
        if "--course-id" in sys.argv:
            try:
                course_id_index = sys.argv.index("--course-id")
                if course_id_index + 1 < len(sys.argv):
                    courseId = sys.argv[course_id_index + 1]
                    safe_print(f"开始获取课程 {courseId} 的评论")
                else:
                    safe_print("错误：--course-id 参数后缺少课程ID值")
                    sys.exit(1)
            except ValueError:
                safe_print("错误：无法解析 --course-id 参数")
                sys.exit(1)
        else:
            # 兼容旧的直接传递课程ID的方式
            courseId = sys.argv[1]
            safe_print(f"开始获取课程 {courseId} 的评论")
    
    if courseId:
        # 构造课程URL
        course_url = f"https://www.icourse163.org/course/course-{courseId}"
        comments = get_course_comments(courseId, course_url)
        
        if not comments:
            safe_print(f"警告：未能获取到课程 {courseId} 的评论")
            comments = []
        
        # 保存到数据库
        try:
            saved_count = db_manager.save_comments(courseId, comments)
            safe_print(f"已保存 {saved_count} 条评论到数据库")
        except Exception as e:
            safe_print(f"保存评论数据失败: {e}")
            sys.exit(1)
        finally:
            db_manager.close()
        return
        
    # 读取课程列表
    try:
        courses_file = os.path.join(data_dir, 'courses.json')
        if not os.path.exists(courses_file):
            courses_file = os.path.join(script_dir, 'data', 'courses.json')
        
        with open(courses_file, 'r', encoding='utf-8') as f:
            courses = json.load(f)
        safe_print(f"读取到 {len(courses)} 门课程")
    except Exception as e:
        safe_print(f"读取课程列表失败: {e}")
        db_manager.close()
        return

    # 使用线程池并发处理所有课程
    safe_print("开始多线程处理所有课程的评论...")
    with concurrent.futures.ThreadPoolExecutor(max_workers=3) as executor:  # 限制最大并发数
        # 提交所有课程的任务
        future_to_course = {
            executor.submit(process_course_comments, course, db_manager): course
            for course in courses
        }
        
        completed = 0
        total_saved = 0
        # 处理完成的任务
        for future in concurrent.futures.as_completed(future_to_course):
            course = future_to_course[future]
            try:
                comments_count = future.result()
                completed += 1
                total_saved += comments_count
                safe_print(f"进度: {completed}/{len(courses)} - 课程 {course['course_name']} 处理完成，保存了 {comments_count} 条评论")
            except Exception as e:
                safe_print(f"处理课程 {course['course_name']} 时出错: {e}")
    
    # 评论数据已保存到数据库中
    safe_print("所有评论数据已保存到MySQL数据库中")
    
    safe_print(f"评论同步完成，总共保存了 {total_saved} 条评论到数据库")
    
    # 关闭数据库连接
    db_manager.close()

if __name__ == '__main__':
    try:
        main()
    except Exception as e:
        safe_print(f"程序执行过程中遇到未处理的异常: {e}")
        import traceback
        traceback.print_exc()
        sys.exit(1)
# -*- coding: utf-8 -*-

# File: get_courses_to_db.py
# 获取每门精品课程的详细信息并保存到数据库
import json
import os
import re
import requests
import sys
import concurrent.futures
import threading
from queue import Queue
import pymysql
from pymysql.cursors import DictCursor
from contextlib import contextmanager

# 确保Python使用UTF-8编码
import io

sys.stdout = io.TextIOWrapper(sys.stdout.buffer, encoding='utf-8')
sys.stderr = io.TextIOWrapper(sys.stderr.buffer, encoding='utf-8')

# 数据库配置
DB_CONFIG = {
    'host': 'localhost',
    'user': 'root',
    'password': '114289',
    'database': 'mooc_db',
    'charset': 'utf8mb4',
    'cursorclass': DictCursor
}

# 线程安全的打印函数
print_lock = threading.Lock()


def safe_print(*args, **kwargs):
    with print_lock:
        print(*args, **kwargs)


# 数据库连接上下文管理器
@contextmanager
def db_connection():
    conn = None
    try:
        conn = pymysql.connect(**DB_CONFIG)
        yield conn
    except Exception as e:
        safe_print(f"数据库连接错误: {e}")
        if conn:
            conn.rollback()
        raise
    finally:
        if conn:
            conn.close()


# 检查记录是否已存在
def record_exists(table, field, value):
    with db_connection() as conn:
        with conn.cursor() as cursor:
            sql = f"SELECT 1 FROM {table} WHERE {field} = %s LIMIT 1"
            cursor.execute(sql, (value,))
            return cursor.fetchone() is not None


# 插入学校信息
def insert_school(school_info):
    if record_exists('school', 'school_id', school_info['schoolId']):
        return school_info['schoolId']

    with db_connection() as conn:
        with conn.cursor() as cursor:
            sql = """
            INSERT INTO school 
            (school_id, school_name, school_sn, school_url)
            VALUES (%s, %s, %s, %s)
            ON DUPLICATE KEY UPDATE
            school_name = VALUES(school_name),
            school_sn = VALUES(school_sn),
            school_url = VALUES(school_url)
            """
            cursor.execute(sql, (
                school_info['schoolId'],
                school_info['schoolName'],
                school_info['schoolSN'],
                school_info['schoolUrl']
            ))
            conn.commit()
            return school_info['schoolId']


# 插入教师信息
def insert_teacher(teacher_info):
    if record_exists('teacher', 'teacher_id', teacher_info['teacherId']):
        return teacher_info['teacherId']

    with db_connection() as conn:
        with conn.cursor() as cursor:
            sql = """
            INSERT INTO teacher 
            (teacher_id, teacher_name, teacher_url)
            VALUES (%s, %s, %s)
            ON DUPLICATE KEY UPDATE
            teacher_name = VALUES(teacher_name),
            teacher_url = VALUES(teacher_url)
            """
            cursor.execute(sql, (
                teacher_info['teacherId'],
                teacher_info['teacherName'],
                teacher_info['teacher_url']
            ))
            conn.commit()
            return teacher_info['teacherId']


# 插入课程类别
def insert_category(category_info):
    if not category_info['categoryId']:
        return None

    if record_exists('category', 'id', category_info['categoryId']):
        return category_info['categoryId']

    with db_connection() as conn:
        with conn.cursor() as cursor:
            sql = """
            INSERT INTO category 
            (id, category, description)
            VALUES (%s, %s, %s)
            ON DUPLICATE KEY UPDATE
            category = VALUES(category),
            description = VALUES(description)
            """
            cursor.execute(sql, (
                category_info['categoryId'],
                category_info['category'] or '',
                f"自动导入的类别: {category_info['category']}"
            ))
            conn.commit()
            return category_info['categoryId']


# 插入课程信息
def insert_course(course_info):
    if record_exists('course', 'course_id', course_info['course_id']):
        return course_info['course_id']

    with db_connection() as conn:
        with conn.cursor() as cursor:
            sql = """
            INSERT INTO course 
            (course_id, category_id, school_id, teacher_id, course_name, 
             enrollment_count, image_url, course_url)
            VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
            ON DUPLICATE KEY UPDATE
            category_id = VALUES(category_id),
            school_id = VALUES(school_id),
            teacher_id = VALUES(teacher_id),
            course_name = VALUES(course_name),
            enrollment_count = VALUES(enrollment_count),
            image_url = VALUES(image_url),
            course_url = VALUES(course_url),
            update_time = CURRENT_TIMESTAMP
            """
            cursor.execute(sql, (
                course_info['course_id'],
                course_info['categoryId'],
                course_info['schoolId'],
                course_info['teacherId'],
                course_info['course_name'],
                course_info['enrollCount'],
                course_info['image_url'],
                course_info['course_url']
            ))
            conn.commit()
            return course_info['course_id']


# 保存课程信息到数据库
def save_course_to_db(course_info):
    try:
        # 先保存关联表数据
        insert_school(course_info)
        insert_teacher(course_info)
        if course_info['categoryId']:
            insert_category(course_info)

        # 再保存课程信息
        course_id = insert_course(course_info)
        safe_print(f"已保存课程到数据库: {course_info['course_name']} (ID: {course_id})")
        return course_id
    except Exception as e:
        safe_print(f"保存课程到数据库时出错: {e}")
        return None


# 获取 JSON 数据
def get_json(url, headers, payload):
    try:
        response = requests.post(url, headers=headers, data=payload)
        response.raise_for_status()
        data = response.json()
        return data
    except Exception as e:
        safe_print(f"Error fetching JSON from {url}: {e}")
        return None


# 获取 HTML 页面
def get_html(url, headers):
    try:
        response = requests.get(url, headers=headers)
        response.raise_for_status()
        return response.text
    except Exception as e:
        safe_print(f"Error fetching HTML from {url}: {e}")
        return None


# 处理单个课程
def process_course(course, headers, result_queue):
    try:
        base = course['mocCourseBaseCardVo']
        # 获取课程详情页解析类别
        course_url = f"https://www.icourse163.org/course/{base['schoolSN']}-{course['id']}"
        # 拼接学校详情页链接
        school_url = f"https://www.icourse163.org/university/{base['schoolSN']}"
        html = get_html(course_url, headers)
        category = None
        categoryId = None
        subfixUrl = None
        if html:
            m = re.search(r'window\.categories\s*=\s*(\[[\s\S]*?);', html)
            if m:
                try:
                    # 修复JSON格式
                    json_str = re.sub(r"(\w+)\s*:", r'"\1":', m.group(1).rstrip(';'))
                    cats = json.loads(json_str)
                    if len(cats) > 1:
                        category = cats[1].get('name')
                        categoryId = cats[1].get('id')
                except Exception as e:
                    safe_print(f"解析类别时出错: {e}")
                    category = None

        teacherUrl = None
        if html:
            # 获取到教师url码，拼接教师详情页URL
            n = re.search(r'subfixUrl\s*:\s*"([^"]+)"', html)
            if n:
                subfixUrl = n.group(1)
                teacherUrl = f"https://www.icourse163.org/u/{subfixUrl}?userId={base['teacherId']}"
            else:
                subfixUrl = None

        course_info = {
            'course_id': course['id'],  # 课程id
            'categoryId': categoryId,  # 类别id
            'course_name': base['name'],  # 课程名称
            'enrollCount': base['enrollCount'],  # 参与人数
            'teacherId': base['teacherId'],  # 教师ID
            'teacherName': base['teacherName'],  # 教师姓名
            'schoolId': base['schoolId'],  # 学校id
            'schoolName': base['schoolName'],  # 学校名称
            'schoolSN': base['schoolSN'],  # 学校sn码
            'schoolUrl': school_url,  # 学校详情页链接
            'category': category,  # 课程类别
            'course_url': course_url,  # 课程链接
            'image_url': base['bigPhoto'],  # 课程封面图链接
            'teacher_url': teacherUrl  # 教师详情页链接
        }

        # 保存到数据库
        db_id = save_course_to_db(course_info)
        if db_id:
            result_queue.put(course_info)
            safe_print(f"已获取并保存课程: {base['name']}")
        return course_info
    except Exception as e:
        safe_print(f"处理课程时发生错误: {e}")
        return None


# 获取单页课程列表
def fetch_page(page_index, list_url, headers, all_courses_queue):
    try:
        safe_print(f"开始获取第 {page_index} 页课程列表...")

        payload = {
            'mocCourseQueryVo': json.dumps({
                'courseId': '1001093001',
                'categoryChannelId': '2001',
                'pageIndex': page_index,
                'pageSize': 20,  # 每页20条数据
                'orderBy': 0
            })
        }

        data = get_json(list_url, headers, payload)
        if not data or 'result' not in data:
            safe_print(f"第 {page_index} 页数据获取失败")
            return 0

        # 将本页的课程添加到队列
        page_courses = data['result']['list']
        for course in page_courses:
            all_courses_queue.put(course)

        safe_print(f"第 {page_index} 页获取成功，本页有 {len(page_courses)} 门课程")
        return len(page_courses)
    except Exception as e:
        safe_print(f"获取第 {page_index} 页课程列表时出错: {e}")
        return 0


def main():
    # 基础配置
    list_url = (
        'https://www.icourse163.org/web/j/mocSearchBean.searchCourseCardByChannelAndCategoryId'
        '.rpc?csrfKey=fab119d583f44bf4819ea977800a7205'
    )
    headers = {
        "accept": "*/*",
        "content-type": "application/x-www-form-urlencoded;charset=UTF-8",
        "origin": "https://www.icourse163.org",
        "cookie": "EDUWEBDEVICE=bb8ba0d5a5e449608343ce8fe38470d9; WM_TID=8yW%2B2QIzQ%2FBEEUQUVQLB5%2Bu%2BfjgVW1Os; MOOC_PRIVACY_INFO_APPROVED=true; hasVolume=true; videoVolume=0.47; videoRate=1.5; hb_MA-A976-948FFA05E931_source=www.bing.com; __yadk_uid=kLv80kRRcVZodfWGr2Mp2cuy1hEHT22e; NTESSTUDYSI=fab119d583f44bf4819ea977800a7205; Hm_lvt_77dc9a9d49448cf5e629e5bebaa5500b=1742288585,1743474513,1743573437; HMACCOUNT=3221244D7D53037B; WM_NI=ZczHZlnbLRc0r7BBaLtCDDJEXiu7J9gCndObr2g%2BBXOA03MUfHGSSOs%2FJ8RuxtbTIxXWfqjgtbOo5oJN%2Bj9FcSIp3nctc2CrMo0aI5%2BujkIDEzTNywrc8TO%2BMEr4MPmiWGU%3D; WM_NIKE=9ca17ae2e6ffcda170e2e6eeb4ea5eb087a8ccb45a8be78aa3c44f929a8fadd642e9e7a3b2ea21898f82b9b32af0fea7c3b92a9abdb6a9d968aebe84b3e23cb2e98ea3e448b89d8ca5c94f9cb7bbd8c933a59da285ce6ab2eea9ccc1548d9f00d4d05fa69889b4d245b1f186d9d17fbcacaeb5cc749c89aa92e96db8be8190b8658a92e58bbc4ea18d8791b266a1acadd3c27a8fb10082cc3fe9aba68ccc5087a69caffc7db2bdf8b5ce218f9bbed5d05cafb799a8d837e2a3; Hm_lpvt_77dc9a9d49448cf5e629e5bebaa5500b=1743574044",
        "referer": "https://www.icourse163.org/course/ZJU-1003377027",
        "user-agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
    }

    # 队列用于存储最终结果和中间结果
    result_queue = Queue()  # 存储处理后的课程信息
    all_courses_queue = Queue()  # 存储所有页面获取到的原始课程数据

    # 总页数 - 根据实际情况修改
    total_pages = 66  # 共有66页课程数据

    # 第一步：多线程获取所有页面的课程列表
    safe_print(f"开始获取所有 {total_pages} 页的课程列表...")

    with concurrent.futures.ThreadPoolExecutor(max_workers=5) as executor:
        # 提交所有页面的获取任务
        page_futures = []
        for page_index in range(1, total_pages + 1):
            page_futures.append(
                executor.submit(fetch_page, page_index, list_url, headers, all_courses_queue)
            )

        # 等待所有页面获取完成
        completed_pages = 0
        for future in concurrent.futures.as_completed(page_futures):
            courses_count = future.result()
            completed_pages += 1
            safe_print(f"进度: {completed_pages}/{total_pages} 页完成")

    # 统计获取到的所有课程数量
    total_courses = all_courses_queue.qsize()
    safe_print(f"所有页面获取完成，共获取到 {total_courses} 门课程")

    # 第二步：多线程处理每个课程的详细信息
    all_courses = []
    while not all_courses_queue.empty():
        all_courses.append(all_courses_queue.get())

    safe_print(f"开始处理 {len(all_courses)} 门课程的详细信息...")

    # 创建线程池处理课程详情
    with concurrent.futures.ThreadPoolExecutor(max_workers=10) as executor:
        # 提交所有课程处理任务
        course_futures = []
        for course in all_courses:
            course_futures.append(
                executor.submit(process_course, course, headers, result_queue)
            )

        # 等待所有课程处理完成
        completed_courses = 0
        for future in concurrent.futures.as_completed(course_futures):
            try:
                future.result()
                completed_courses += 1
                if completed_courses % 10 == 0:
                    safe_print(f"课程详情进度: {completed_courses}/{len(all_courses)}")
            except Exception as e:
                safe_print(f"处理课程详情时出错: {e}")

    # 从队列中收集所有结果
    courses = []
    while not result_queue.empty():
        courses.append(result_queue.get())

    safe_print(f"全部处理完成，最终保存 {len(courses)} 门课程到数据库")
    # 课程数据已保存到MySQL数据库中，无需额外的JSON文件

if __name__ == '__main__':
    # 确保pymysql库已安装
    try:
        import pymysql
    except ImportError:
        safe_print("请先安装pymysql库：pip install pymysql")
        sys.exit(1)

    main()

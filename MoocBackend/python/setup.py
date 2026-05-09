#!/usr/bin/env python
# -*- coding: utf-8 -*-

"""
自动安装Python依赖的脚本
"""

import os
import sys
import subprocess
import platform

def main():
    print("=" * 50)
    print("Python依赖自动安装脚本")
    print("=" * 50)
    
    # 显示Python版本
    print(f"Python版本: {sys.version}")
    print(f"运行平台: {platform.platform()}")
    
    # 检查pip是否可用
    try:
        subprocess.run([sys.executable, "-m", "pip", "--version"], check=True)
    except subprocess.CalledProcessError:
        print("错误: pip不可用，请安装pip后再试")
        return 1
    
    # 获取当前脚本目录
    current_dir = os.path.dirname(os.path.abspath(__file__))
    requirements_file = os.path.join(current_dir, "requirements.txt")
    
    # 检查requirements.txt是否存在
    if not os.path.exists(requirements_file):
        print(f"错误: 未找到依赖文件: {requirements_file}")
        return 1
    
    # 安装依赖
    print("开始安装Python依赖...")
    try:
        subprocess.run([sys.executable, "-m", "pip", "install", "-r", requirements_file], check=True)
        print("依赖安装成功！")
    except subprocess.CalledProcessError as e:
        print(f"依赖安装失败: {e}")
        return 1
    
    print("=" * 50)
    return 0

if __name__ == "__main__":
    sys.exit(main()) 
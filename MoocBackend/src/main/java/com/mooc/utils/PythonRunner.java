package com.mooc.utils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.io.File;

@Component
public class PythonRunner {

    @Value("${mooc.python.scriptPath}")
    private String scriptPath;
    
    @PostConstruct
    public void init() {
        System.out.println("PythonRunner初始化完成，使用MySQL数据库存储");
    }

    /**
     * 执行Python脚本
     * @param scriptName 脚本名称
     * @param args 参数
     * @return 执行结果
     */
    public String runScript(String scriptName, String... args) {
        try {
            // 确保脚本路径存在
            File scriptFile = new File(scriptPath, scriptName);
            if (!scriptFile.exists()) {
                throw new RuntimeException("Python脚本不存在: " + scriptFile.getAbsolutePath());
            }
            
            List<String> command = new ArrayList<>();
            command.add("/opt/mooc/python-env/bin/python");
            command.add("python");
            command.add("-u"); // 强制Python输出不使用缓冲
            command.add(scriptFile.getAbsolutePath()); // 使用脚本的绝对路径
            command.addAll(Arrays.asList(args));
            
            System.out.println("执行命令: " + String.join(" ", command));

            ProcessBuilder processBuilder = new ProcessBuilder(command);
            processBuilder.redirectErrorStream(true);
            
            // 设置工作目录为Python脚本所在目录
            processBuilder.directory(new File(scriptPath));
            System.out.println("设置工作目录: " + scriptPath);

            // 设置环境变量，强制Python使用UTF-8编码
              Map<String, String> env = processBuilder.environment();
            env.put("PYTHONIOENCODING", "utf-8");
            env.put("LANG", "zh_CN.UTF-8");
            
            Process process = processBuilder.start();

            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                    System.out.println("Python输出: " + line);
                }
            }

            // 等待进程完成，设置超时（30分钟，原来为3分钟）
            boolean completed = process.waitFor(30, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                throw new RuntimeException("Python脚本执行超时: " + scriptName);
            }

            int exitCode = process.exitValue();
            if (exitCode != 0) {
                throw new RuntimeException("Python脚本执行失败: " + scriptName + "，退出码: " + exitCode);
            }

            return output.toString();
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("执行Python脚本时出错: " + e.getMessage(), e);
        }
    }
}
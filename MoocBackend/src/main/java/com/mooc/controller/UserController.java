package com.mooc.controller;

import com.mooc.common.Result;
import com.mooc.entity.User;
import com.mooc.service.UserService;
import com.mooc.utils.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Value("${mooc.n8n.webhook-url:http://8.138.44.98:5678/webhook-test/school_ai_chat}")
    private String n8nWebhookUrl;

    @Value("${mooc.n8n.connect-timeout:10000}")
    private Integer n8nConnectTimeout;

    @Value("${mooc.n8n.read-timeout:60000}")
    private Integer n8nReadTimeout;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData) {
        String userAccount = loginData.get("userAccount");
        String password = loginData.get("password");
        
        if (!StringUtils.hasText(userAccount) || !StringUtils.hasText(password)) {
            return Result.error("用户名和密码不能为空");
        }
        
        User user = userService.login(userAccount, password);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        
        // 生成JWT Token
        String token = JwtUtil.generateToken(user.getUserId(), user.getUserRole());
        
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        
        return Result.success(result);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        if (user == null || !StringUtils.hasText(user.getUserAccount()) || 
            !StringUtils.hasText(user.getUserName()) || !StringUtils.hasText(user.getUserPwd())) {
            return Result.error("用户信息不完整");
        }
        
        // 检查账号是否已存在
        if (userService.isAccountExists(user.getUserAccount())) {
            return Result.error("用户账号已存在");
        }
        
        // 检查邮箱是否已存在
        if (StringUtils.hasText(user.getUserEmail()) && userService.isEmailExists(user.getUserEmail())) {
            return Result.error("邮箱已被注册");
        }
        
        User registeredUser = userService.register(user);
        if (registeredUser == null) {
            return Result.error("注册失败");
        }
        
        return Result.success(registeredUser);
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<User> getUserProfile(HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        User user = userService.getUserById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        return Result.success(user);
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestBody User user, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        user.setUserId(userId);
        // 不允许通过此接口修改密码、角色和状态
        user.setUserPwd(null);
        user.setUserRole(null);
        user.setUserStatus(null);
        
        boolean success = userService.updateUser(user);
        if (success) {
            return Result.success("更新成功");
        } else {
            return Result.error("更新失败");
        }
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public Result<String> changePassword(@RequestBody Map<String, String> passwordData, HttpServletRequest request) {
        Integer userId = (Integer) request.getAttribute("userId");
        if (userId == null) {
            return Result.error("用户未登录");
        }
        
        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");
        
        if (!StringUtils.hasText(oldPassword) || !StringUtils.hasText(newPassword)) {
            return Result.error("旧密码和新密码不能为空");
        }
        
        boolean success = userService.changePassword(userId, oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        } else {
            return Result.error("旧密码错误或修改失败");
        }
    }

    /**
     * 检查用户账号是否存在
     */
    @GetMapping("/check-account")
    public Result<Boolean> checkAccount(@RequestParam String userAccount) {
        if (!StringUtils.hasText(userAccount)) {
            return Result.error("用户账号不能为空");
        }
        
        boolean exists = userService.isAccountExists(userAccount);
        return Result.success(exists);
    }

    /**
     * 检查邮箱是否存在
     */
    @GetMapping("/check-email")
    public Result<Boolean> checkEmail(@RequestParam String userEmail) {
        if (!StringUtils.hasText(userEmail)) {
            return Result.error("邮箱不能为空");
        }
        
        boolean exists = userService.isEmailExists(userEmail);
        return Result.success(exists);
    }

    @PostMapping("/ai/chat")
    public Result<Map<String, Object>> aiChat(@RequestBody Map<String, Object> chatData, HttpServletRequest request) {
        Integer loginUserId = (Integer) request.getAttribute("userId");
        if (loginUserId == null) {
            return Result.error("用户未登录");
        }

        String userMessage = toSafeText(chatData.get("userMessage"));
        if (!StringUtils.hasText(userMessage)) {
            userMessage = toSafeText(chatData.get("question"));
        }
        if (!StringUtils.hasText(userMessage)) {
            return Result.error("消息不能为空");
        }

        String sessionId = toSafeText(chatData.get("sessionId"));
        if (!StringUtils.hasText(sessionId)) {
            sessionId = UUID.randomUUID().toString();
        }

        String authorization = toSafeText(request.getHeader("Authorization"));
        if (!StringUtils.hasText(authorization)) {
            return Result.error("缺少Authorization请求头");
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("userId", loginUserId);
        payload.put("userMessage", userMessage);
        payload.put("sessionId", sessionId);
        payload.put("question", userMessage);

        try {
            Map<String, Object> n8nResult = invokeN8nWebhook(payload, authorization);
            Object raw = n8nResult.get("raw");
            String reply = extractReply(raw);

            Map<String, Object> result = new HashMap<>();
            result.put("userId", loginUserId);
            result.put("sessionId", sessionId);
            result.put("reply", StringUtils.hasText(reply) ? reply : "AI服务已处理请求");
            result.put("n8nResponse", raw);
            result.put("n8nStatusCode", n8nResult.get("statusCode"));
            result.put("n8nWebhookUrl", n8nResult.get("url"));
            return Result.success(result);
        } catch (Exception e) {
            return Result.error("调用AI服务失败：" + e.getMessage());
        }
    }

    private Map<String, Object> invokeN8nWebhook(Map<String, Object> payload, String authorization) throws Exception {
        try {
            return doInvokeWebhook(n8nWebhookUrl, payload, authorization);
        } catch (Exception e) {
            String fallbackUrl = buildFallbackWebhookUrl(n8nWebhookUrl);
            if (StringUtils.hasText(fallbackUrl)) {
                return doInvokeWebhook(fallbackUrl, payload, authorization);
            }
            throw e;
        }
    }

    private Map<String, Object> doInvokeWebhook(String webhookUrl, Map<String, Object> payload, String authorization) throws Exception {
        HttpURLConnection connection = (HttpURLConnection) new URL(webhookUrl).openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(n8nConnectTimeout);
        connection.setReadTimeout(n8nReadTimeout);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
        connection.setRequestProperty("Accept", "application/json");
        connection.setRequestProperty("Authorization", authorization);

        byte[] requestBody = objectMapper.writeValueAsBytes(payload);
        connection.getOutputStream().write(requestBody);

        int statusCode = connection.getResponseCode();
        InputStream stream = statusCode >= 200 && statusCode < 300 ? connection.getInputStream() : connection.getErrorStream();
        String responseBody = stream == null ? "" : new String(stream.readAllBytes(), StandardCharsets.UTF_8);

        if (statusCode < 200 || statusCode >= 300) {
            throw new RuntimeException("HTTP " + statusCode + " " + responseBody);
        }

        Object parsed;
        if (!StringUtils.hasText(responseBody)) {
            parsed = "";
        } else {
            try {
                parsed = objectMapper.readValue(responseBody, Object.class);
            } catch (Exception e) {
                parsed = responseBody;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("statusCode", statusCode);
        result.put("raw", parsed);
        result.put("url", webhookUrl);
        return result;
    }

    private String buildFallbackWebhookUrl(String webhookUrl) {
        if (!StringUtils.hasText(webhookUrl)) {
            return "";
        }
        if (webhookUrl.contains("/webhook-test/")) {
            return webhookUrl.replace("/webhook-test/", "/webhook/");
        }
        return "";
    }

    private String extractReply(Object response) {
        if (response == null) {
            return "";
        }
        if (response instanceof String) {
            return ((String) response).trim();
        }
        if (response instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) response;
            String[] fields = {"reply", "answer", "message", "output", "text", "content"};
            for (String field : fields) {
                Object value = map.get(field);
                if (value instanceof String && StringUtils.hasText((String) value)) {
                    return ((String) value).trim();
                }
            }
            Object data = map.get("data");
            if (data != null) {
                String nested = extractReply(data);
                if (StringUtils.hasText(nested)) {
                    return nested;
                }
            }
            return "";
        }
        if (response instanceof Iterable) {
            for (Object item : (Iterable<?>) response) {
                String nested = extractReply(item);
                if (StringUtils.hasText(nested)) {
                    return nested;
                }
            }
        }
        return "";
    }

    private String toSafeText(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}

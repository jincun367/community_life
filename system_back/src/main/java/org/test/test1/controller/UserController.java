package org.test.test1.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.test.test1.entity.User;
import org.test.test1.service.UserService;
import org.test.test1.utils.JwtUtil;

import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = "*")
@Tag(name = "用户管理模块", description = "用户登录注册接口")
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "通过邮箱和密码登录")
    public Map<String, Object> login(@RequestBody Map<String, String> loginData) {
        Map<String, Object> result = new HashMap<>();
        
        String email = loginData.get("email");
        String password = loginData.get("password");

        User user = userService.login(email, password);
        if (user != null) {
            String token = jwtUtil.generateToken(user.getId(), user.getUsername(), user.getRole());
            result.put("code", 200);
            result.put("msg", "登录成功");
            result.put("token", token);
            result.put("username", user.getUsername());
            result.put("role", user.getRole());
            return result;
        }

        result.put("code", 401);
        result.put("msg", "邮箱或密码错误");
        return result;
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户")
    public Map<String, Object> register(@RequestBody Map<String, String> registerData) {
        Map<String, Object> result = new HashMap<>();
        
        String username = registerData.get("username");
        String email = registerData.get("email");
        String password = registerData.get("password");

        if (username == null || username.isEmpty() ||
            email == null || email.isEmpty() ||
            password == null || password.isEmpty()) {
            result.put("code", 400);
            result.put("msg", "请填写完整信息");
            return result;
        }

        if (userService.isEmailExists(email)) {
            result.put("code", 400);
            result.put("msg", "该邮箱已被注册");
            return result;
        }

        boolean success = userService.register(username, email, password);
        if (success) {
            result.put("code", 200);
            result.put("msg", "注册成功");
        } else {
            result.put("code", 500);
            result.put("msg", "注册失败，请稍后重试");
        }
        return result;
    }

    @GetMapping("/info")
    @Operation(summary = "获取当前用户信息", description = "根据token获取登录用户信息")
    public Map<String, Object> getUserInfo(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        User user = userService.getUserInfo(userId);
        if (user != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("avatar", user.getAvatar());
            userMap.put("phone", user.getPhone());
            userMap.put("bio", user.getBio());
            userMap.put("createTime", user.getCreateTime());
            userMap.put("role", user.getRole());

            result.put("code", 200);
            result.put("data", userMap);
            return result;
        }

        result.put("code", 404);
        result.put("msg", "用户不存在");
        return result;
    }

    @PutMapping("/update")
    @Operation(summary = "更新用户信息", description = "更新用户名、头像、手机号、简介")
    public Map<String, Object> updateUserInfo(HttpServletRequest request, @RequestBody Map<String, String> updateData) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        User user = new User();
        user.setId(userId);
        user.setUsername(updateData.get("username"));
        user.setAvatar(updateData.get("avatar"));
        user.setPhone(updateData.get("phone"));
        user.setBio(updateData.get("bio"));

        boolean success = userService.updateUserInfo(user);
        if (success) {
            result.put("code", 200);
            result.put("msg", "更新成功");
        } else {
            result.put("code", 500);
            result.put("msg", "更新失败");
        }
        return result;
    }

    @PutMapping("/password")
    @Operation(summary = "修改密码", description = "修改当前用户密码")
    public Map<String, Object> updatePassword(HttpServletRequest request, @RequestBody Map<String, String> passwordData) {
        Map<String, Object> result = new HashMap<>();
        Integer userId = (Integer) request.getAttribute("userId");

        String oldPassword = passwordData.get("oldPassword");
        String newPassword = passwordData.get("newPassword");

        if (oldPassword == null || oldPassword.isEmpty() || newPassword == null || newPassword.isEmpty()) {
            result.put("code", 400);
            result.put("msg", "请填写完整信息");
            return result;
        }

        boolean success = userService.updatePassword(userId, oldPassword, newPassword);
        if (success) {
            result.put("code", 200);
            result.put("msg", "密码修改成功");
        } else {
            result.put("code", 400);
            result.put("msg", "原密码错误");
        }
        return result;
    }
}
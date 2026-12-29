package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SysUserRepository userRepository;

    public AuthController(SysUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        SysUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("密码错误");
        }
        user.setPassword(null);
        return Result.ok(user);
    }

    @PostMapping("/register")
    public Result<SysUser> register(@RequestBody Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        String nickname = body.get("nickname");
        String phone = body.get("phone");
        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户名不能为空");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new RuntimeException("密码不能为空");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new RuntimeException("手机号不能为空");
        }
        if (!phone.trim().matches("^1\\d{10}$")) {
            throw new RuntimeException("手机号需为11位数字且以1开头");
        }
        if (userRepository.findByPhone(phone.trim()).isPresent()) {
            throw new RuntimeException("该手机号已被注册");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username.trim());
        user.setPassword(password);
        user.setNickname(nickname == null || nickname.trim().isEmpty() ? username.trim() : nickname.trim());
        user.setPhone(phone.trim());
        // role 默认 USER，由 SysUser 的 @PrePersist 兜底
        SysUser saved = userRepository.save(user);
        saved.setPassword(null);
        return Result.ok(saved);
    }

    @GetMapping("/users")
    public Result<List<SysUser>> users(@RequestHeader("X-User-Id") Long userId) {
        String role = userRepository.findById(userId)
                .map(u -> u.getRole()).orElse("USER");
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("仅管理员可查看用户列表");
        }
        List<SysUser> list = userRepository.findAll();
        list.forEach(u -> u.setPassword(null));
        return Result.ok(list);
    }

    // 修改当前用户的昵称、手机号
    @PutMapping("/profile")
    public Result<SysUser> updateProfile(@RequestHeader("X-User-Id") Long userId,
                                         @RequestBody Map<String, String> body) {
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        String nickname = body.get("nickname");
        String phone = body.get("phone");
        if (nickname != null && !nickname.trim().isEmpty()) {
            user.setNickname(nickname.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            if (!phone.trim().matches("^1\\d{10}$")) {
                throw new RuntimeException("手机号需为11位数字且以1开头");
            }
            // 查重：排除自己
            Optional<SysUser> existing = userRepository.findByPhone(phone.trim());
            if (existing.isPresent() && !existing.get().getId().equals(userId)) {
                throw new RuntimeException("该手机号已被其他账号占用");
            }
            user.setPhone(phone.trim());
        }
        SysUser saved = userRepository.save(user);
        saved.setPassword(null);
        return Result.ok(saved);
    }

    // 修改当前用户密码
    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestHeader("X-User-Id") Long userId,
                                       @RequestBody Map<String, String> body) {
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            throw new RuntimeException("请输入原密码");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new RuntimeException("新密码不能为空");
        }
        if (newPassword.equals(oldPassword)) {
            throw new RuntimeException("新密码不能与原密码相同");
        }
        SysUser user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        // 校验原密码
        if (!oldPassword.equals(user.getPassword())) {
            throw new RuntimeException("原密码错误");
        }
        user.setPassword(newPassword);
        userRepository.save(user);
        return Result.ok(null);
    }
}
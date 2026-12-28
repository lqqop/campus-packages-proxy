package com.example.cpp.controller;

import com.example.cpp.common.Result;
import com.example.cpp.entity.SysUser;
import com.example.cpp.repository.SysUserRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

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

    @GetMapping("/users")
    public Result<List<SysUser>> users() {
        List<SysUser> list = userRepository.findAll();
        list.forEach(u -> u.setPassword(null));
        return Result.ok(list);
    }
}
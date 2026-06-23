package com.snnu.forum.controller;

import com.snnu.forum.entity.User;
import com.snnu.forum.mapper.UserMapper;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Controller
public class UserController {

    @Autowired
    private UserMapper userMapper;

    // 显示登录页
    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        // 生成验证码并存入session
        String captcha = generateCaptcha();
        session.setAttribute("captcha", captcha);
        return "login";
    }

    // 处理登录
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        @RequestParam String captcha,
                        HttpSession session,
                        Model model) {
        // 1. 验证验证码
        String sessionCaptcha = (String) session.getAttribute("captcha");
        if (sessionCaptcha == null || !sessionCaptcha.equalsIgnoreCase(captcha)) {
            model.addAttribute("error", "验证码错误");
            // 生成新验证码
            String newCaptcha = generateCaptcha();
            session.setAttribute("captcha", newCaptcha);
            return "login";
        }

        // 2. 验证用户名密码
        User user = userMapper.login(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            session.setAttribute("username", user.getUsername());
            // 登录成功后清除验证码（可选）
            session.removeAttribute("captcha");
            return "redirect:/home";
        } else {
            model.addAttribute("error", "用户名或密码错误");
            // 生成新验证码
            String newCaptcha = generateCaptcha();
            session.setAttribute("captcha", newCaptcha);
            return "login";
        }
    }

    // 刷新验证码 API
    @GetMapping("/refresh-captcha")
    @ResponseBody
    public Map<String, String> refreshCaptcha(HttpSession session) {
        String captcha = generateCaptcha();
        session.setAttribute("captcha", captcha);
        Map<String, String> result = new HashMap<>();
        result.put("captcha", captcha);
        return result;
    }

    // 生成验证码方法
    private String generateCaptcha() {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // 去除易混淆字符
        StringBuilder code = new StringBuilder();
        Random random = new Random();
        for (int i = 0; i < 4; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    // 显示注册页
    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // 处理注册
    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam(required = false) String email,
                           Model model) {
        // 检查用户名是否存在
        if (userMapper.countByUsername(username) > 0) {
            model.addAttribute("error", "用户名已存在");
            return "register";
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setEmail(email);

        if (userMapper.register(user) > 0) {
            model.addAttribute("message", "注册成功，请登录");
            return "login";
        } else {
            model.addAttribute("error", "注册失败");
            return "register";
        }
    }

    // 退出登录
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
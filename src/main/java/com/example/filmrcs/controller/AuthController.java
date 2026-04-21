package com.example.filmrcs.controller;

import com.example.filmrcs.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("error", "用户名或密码错误");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "login";
    }

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model) {
        
        if (username == null || username.trim().isEmpty()) {
            model.addAttribute("registerError", "用户名不能为空");
            return "login";
        }
        
        if (password == null || password.length() < 4) {
            model.addAttribute("registerError", "密码至少4位");
            return "login";
        }
        
        if (!password.equals(confirmPassword)) {
            model.addAttribute("registerError", "两次密码输入不一致");
            return "login";
        }
        
        try {
            userService.registerUser(username, password);
            return "redirect:/login?registered=true";
        } catch (IllegalArgumentException e) {
            model.addAttribute("registerError", e.getMessage());
            return "login";
        }
    }
}

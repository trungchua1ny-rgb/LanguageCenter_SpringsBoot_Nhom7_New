package com.langcenter.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Chỉ xử lý GET /login — hiển thị trang login.
 * POST /login được Spring Security xử lý tự động (loginProcessingUrl).
 * Logout cũng do Spring Security xử lý.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Tài khoản hoặc mật khẩu không đúng.");
        }
        if (logout != null) {
            model.addAttribute("successMsg", "Bạn đã đăng xuất thành công.");
        }
        return "login"; // → templates/login.html
    }
}

package com.langcenter.controller;

import com.langcenter.model.Enrollment;
import com.langcenter.repository.EnrollmentRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/enrollments")
public class EnrollmentAdminController {

    private final EnrollmentRepository enrollRepo;

    public EnrollmentAdminController(EnrollmentRepository enrollRepo) {
        this.enrollRepo = enrollRepo;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        List<Enrollment> list = (status != null && !status.isBlank())
            ? enrollRepo.findByStatusForAdmin(status)
            : enrollRepo.findAllForAdmin();
        model.addAttribute("enrollments",  list);
        model.addAttribute("activeStatus", status);
        model.addAttribute("countPending",  enrollRepo.countByPaymentStatus("pending"));
        model.addAttribute("countPaid",     enrollRepo.countByPaymentStatus("paid"));
        model.addAttribute("countRefunded", enrollRepo.countByPaymentStatus("refunded"));
        return "admin/enrollment-manage";
    }

    @PostMapping("/approve/{id}")
    @Transactional
    public String approve(@PathVariable int id, RedirectAttributes ra) {
        updateStatus(id, "paid");
        ra.addFlashAttribute("successMsg", "Đã xác nhận thanh toán!");
        return "redirect:/admin/enrollments?status=pending";
    }

    @PostMapping("/cancel/{id}")
    @Transactional
    public String cancel(@PathVariable int id, RedirectAttributes ra) {
        updateStatus(id, "cancelled");
        ra.addFlashAttribute("successMsg", "Đã hủy đăng ký.");
        return "redirect:/admin/enrollments";
    }

    @PostMapping("/refund/{id}")
    @Transactional
    public String refund(@PathVariable int id, RedirectAttributes ra) {
        updateStatus(id, "refunded");
        ra.addFlashAttribute("successMsg", "Đã hoàn tiền.");
        return "redirect:/admin/enrollments?status=paid";
    }

    private void updateStatus(int id, String status) {
        Optional<Enrollment> opt = enrollRepo.findById(id);
        opt.ifPresent(e -> {
            e.setPaymentStatus(status);
            if ("paid".equals(status)) e.setPaidAt(LocalDateTime.now());
            else e.setPaidAt(null);
            enrollRepo.save(e);
        });
    }
}
package com.langcenter.controller;

import com.langcenter.model.User;
import com.langcenter.repository.EnrollmentRepository;
import com.langcenter.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/students")
public class StudentAdminController {

    private final UserRepository       userRepo;
    private final EnrollmentRepository enrollRepo;

    public StudentAdminController(UserRepository userRepo, EnrollmentRepository enrollRepo) {
        this.userRepo   = userRepo;
        this.enrollRepo = enrollRepo;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q, Model model) {
        List<User> students = (q != null && !q.isBlank())
            ? userRepo.searchStudents(q)
            : userRepo.findByRoleOrderByCreatedAtDesc("student");
            
        // ĐÃ FIX: Tính số lớp Đã Thanh Toán cho TỪNG học viên (dùng ID của học viên đó)
        students.forEach(s ->
            s.setEnrollmentCount((int) enrollRepo.countByStudentIdAndPaymentStatus(s.getId(), "paid")));
            
        model.addAttribute("students",   students);
        model.addAttribute("totalCount", students.size());
        model.addAttribute("keyword",    q);
        return "admin/student-list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable int id, Model model, RedirectAttributes ra) {
        Optional<User> opt = userRepo.findById(id);
        if (opt.isEmpty()) { 
            ra.addFlashAttribute("errorMsg", "Không tìm thấy học viên."); 
            return "redirect:/admin/students"; 
        }
        
        User student = opt.get();
        // Tính lại số lớp cho trang chi tiết
        student.setEnrollmentCount((int) enrollRepo.countByStudentIdAndPaymentStatus(student.getId(), "paid"));
        
        model.addAttribute("student",     student);
        model.addAttribute("enrollments", enrollRepo.findByStudentId(id));
        return "admin/student-detail";
    }

    @PostMapping("/toggle/{id}")
    @Transactional
    public String toggle(@PathVariable int id, RedirectAttributes ra) {
        userRepo.toggleActive(id);
        ra.addFlashAttribute("successMsg", "Đã cập nhật trạng thái tài khoản.");
        return "redirect:/admin/students";
    }
}
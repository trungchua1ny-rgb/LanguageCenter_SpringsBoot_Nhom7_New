package com.langcenter.controller;

import com.langcenter.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final CourseRepository     courseRepo;
    private final SchoolClassRepository classRepo;
    private final UserRepository       userRepo;
    private final EnrollmentRepository enrollRepo;

    public AdminDashboardController(CourseRepository courseRepo,
                                    SchoolClassRepository classRepo,
                                    UserRepository userRepo,
                                    EnrollmentRepository enrollRepo) {
        this.courseRepo = courseRepo;
        this.classRepo  = classRepo;
        this.userRepo   = userRepo;
        this.enrollRepo = enrollRepo;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // 4 thẻ thống kê
        model.addAttribute("totalCourses",  courseRepo.countByActiveTrue());
        model.addAttribute("totalClasses",  classRepo.countByStatus("ongoing"));
        model.addAttribute("totalStudents", userRepo.countByRole("student"));
        model.addAttribute("totalPending",  enrollRepo.countByPaymentStatus("pending"));

        // Bảng 5 đăng ký mới nhất
        model.addAttribute("recentEnrollments",
            enrollRepo.findRecentEnrollments(PageRequest.of(0, 5)));

        return "admin/dashboard"; // → templates/admin/dashboard.html
    }
}

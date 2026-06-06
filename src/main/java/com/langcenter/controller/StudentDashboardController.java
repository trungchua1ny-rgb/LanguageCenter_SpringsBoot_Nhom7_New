package com.langcenter.controller;

import com.langcenter.model.Enrollment;
import com.langcenter.repository.EnrollmentRepository;
import com.langcenter.security.AuthHelper;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/student")
public class StudentDashboardController {

    private final EnrollmentRepository enrollRepo;

    public StudentDashboardController(EnrollmentRepository enrollRepo) {
        this.enrollRepo = enrollRepo;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        int studentId = AuthHelper.getCurrentUserId();

        // 1. TỐI ƯU: Lấy danh sách trực tiếp từ Database theo studentId
        List<Enrollment> myClasses = enrollRepo.findByStudentId(studentId);

        // 2. Phân loại danh sách
        List<Enrollment> ongoingClasses = new ArrayList<>();
        long upcomingCount = 0;
        long finishedCount = 0;

        for (Enrollment e : myClasses) {
            if (e.getSchoolClass() != null) {
                String status = e.getSchoolClass().getStatus();
                // LƯU Ý: Kiểm tra chính xác giá trị status trong Database (vd: "ongoing", "ACTIVE", "upcoming")
                if ("ongoing".equalsIgnoreCase(status)) {
                    ongoingClasses.add(e);
                } else if ("upcoming".equalsIgnoreCase(status)) {
                    upcomingCount++;
                } else if ("finished".equalsIgnoreCase(status)) {
                    finishedCount++;
                }
            }
        }

        // 3. Bơm dữ liệu xuống View
        model.addAttribute("myClasses", myClasses);
        model.addAttribute("ongoingClasses", ongoingClasses);
        model.addAttribute("activeCount", ongoingClasses.size());
        model.addAttribute("upcomingCount", upcomingCount);
        model.addAttribute("finishedCount", finishedCount);
        model.addAttribute("totalHours", ongoingClasses.size() * 40); 
        model.addAttribute("currentUser", AuthHelper.getCurrentUser());
        model.addAttribute("currentUri", "/student/dashboard");
        
        return "student/dashboard-student";
    }

    @GetMapping("/my-classes")
    public String myClasses(Model model) { 
        int studentId = AuthHelper.getCurrentUserId();
        model.addAttribute("myClasses", enrollRepo.findByStudentId(studentId));
        return "student/my-classes"; 
    }
    
    @GetMapping("/schedule")
    public String schedule() { return "student/my-schedule"; }
    
    @GetMapping("/grades")
    public String grades() { return "student/my-grades"; }
}
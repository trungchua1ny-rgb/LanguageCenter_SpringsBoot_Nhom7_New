	package com.langcenter.controller;
	
	import com.langcenter.model.Enrollment;
	import com.langcenter.model.User;
	import com.langcenter.repository.EnrollmentRepository;
	import com.langcenter.repository.SchoolClassRepository;
	import com.langcenter.security.AuthHelper;
	import jakarta.transaction.Transactional;
	import org.springframework.stereotype.Controller;
	import org.springframework.ui.Model;
	import org.springframework.web.bind.annotation.*;
	import org.springframework.web.servlet.mvc.support.RedirectAttributes;
	import java.time.LocalDate;
	import java.util.Arrays;
	
	@Controller
	@RequestMapping("/student/courses")
	public class EnrollmentStudentController {
	
	    private final EnrollmentRepository  enrollRepo;
	    private final SchoolClassRepository classRepo;
	
	    public EnrollmentStudentController(EnrollmentRepository enrollRepo,
	                                       SchoolClassRepository classRepo) {
	        this.enrollRepo = enrollRepo;
	        this.classRepo  = classRepo;
	    }
	
	    @GetMapping
	    public String list(Model model) {
	        model.addAttribute("availableClasses",
	            classRepo.findByStatusInOrderByStartDateAsc(Arrays.asList("upcoming", "ongoing")));
	        int studentId = AuthHelper.getCurrentUserId();
	        model.addAttribute("studentId", studentId);
	        return "student/enrollment";
	    }
	
	    @PostMapping
	    @Transactional
	    public String enroll(@RequestParam int classId, RedirectAttributes ra) {
	        int studentId = AuthHelper.getCurrentUserId();
	
	        // Kiểm tra đã đăng ký chưa
	        if (enrollRepo.existsByStudentIdAndSchoolClassIdAndPaymentStatusNot(
	                studentId, classId, "cancelled")) {
	            ra.addFlashAttribute("errorMsg", "Bạn đã đăng ký lớp này rồi!");
	            return "redirect:/student/courses";
	        }
	
	        // Kiểm tra còn chỗ không
	        var cls = classRepo.findById(classId);
	        if (cls.isEmpty()) {
	            ra.addFlashAttribute("errorMsg", "Lớp học không tồn tại.");
	            return "redirect:/student/courses";
	        }
	
	        long currentCount = enrollRepo.countActiveByClassId(classId);
	        if (currentCount >= cls.get().getCourse().getMaxStudents()) {
	            ra.addFlashAttribute("errorMsg", "Lớp học đã đầy!");
	            return "redirect:/student/courses";
	        }
	
	        // Tạo enrollment
	        Enrollment e = new Enrollment();
	        User currentUser = AuthHelper.getCurrentUser();
	        if (currentUser != null) {
	            e.setStudent(currentUser);
	        }
	        cls.ifPresent(e::setSchoolClass);
	        e.setEnrolledDate(LocalDate.now());
	        e.setPaymentStatus("pending");
	        enrollRepo.save(e);
	
	        ra.addFlashAttribute("successMsg", "Đăng ký thành công! Vui lòng chờ xác nhận thanh toán.");
	        return "redirect:/student/courses";
	    }
	}
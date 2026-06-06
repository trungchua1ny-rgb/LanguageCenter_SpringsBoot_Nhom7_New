package com.langcenter.controller;

import com.langcenter.model.Course;
import com.langcenter.model.Level;
import com.langcenter.model.User;
import com.langcenter.repository.CourseRepository;
import com.langcenter.repository.LevelRepository;
import com.langcenter.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/courses")
public class CourseController {

    private final CourseRepository courseRepo;
    private final LevelRepository  levelRepo;
    private final UserRepository   userRepo;

    public CourseController(CourseRepository courseRepo,
                            LevelRepository levelRepo,
                            UserRepository userRepo) {
        this.courseRepo = courseRepo;
        this.levelRepo  = levelRepo;
        this.userRepo   = userRepo;
    }

    // ── GET danh sách ─────────────────────────────────────────
    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseRepo.findAllByOrderByIdDesc());
        return "admin/course-list";
    }

    // ── GET form thêm mới ─────────────────────────────────────
    @GetMapping("/new")
    public String addForm(Model model) {
      //  model.addAttribute("course",   new Course());
        model.addAttribute("levels",   levelRepo.findAllByOrderBySortOrderAsc());
        model.addAttribute("teachers", userRepo.findByRoleAndIsActiveTrueOrderByFullName("teacher"));
        return "admin/course-form";
    }

    // ── GET form sửa ──────────────────────────────────────────
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable int id, Model model,
                           RedirectAttributes ra) {
        Optional<Course> opt = courseRepo.findById(id);
        if (opt.isEmpty()) {
            ra.addFlashAttribute("errorMsg", "Không tìm thấy khóa học.");
            return "redirect:/admin/courses";
        }
        model.addAttribute("course",   opt.get());
        model.addAttribute("levels",   levelRepo.findAllByOrderBySortOrderAsc());
        model.addAttribute("teachers", userRepo.findByRoleAndIsActiveTrueOrderByFullName("teacher"));
        return "admin/course-form";
    }

    // ── POST lưu (thêm + sửa dùng chung) ─────────────────────
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer id,
                       @RequestParam String name,
                       @RequestParam(required = false) String description,
                       @RequestParam int levelId,
                       @RequestParam(required = false) Integer teacherId,
                       @RequestParam int durationWeeks,
                       @RequestParam double tuitionFee,
                       @RequestParam int maxStudents,
                       @RequestParam(defaultValue = "false") boolean active,
                       RedirectAttributes ra) {

        Course course = (id != null)
            ? courseRepo.findById(id).orElse(new Course())
            : new Course();

        course.setName(name.trim());
        course.setDescription(description);
        course.setDurationWeeks(durationWeeks);
        course.setTuitionFee(tuitionFee);
        course.setMaxStudents(maxStudents);
        course.setActive(active);

        // Set Level
        levelRepo.findById(levelId).ifPresent(course::setLevel);

        // Set Teacher (nullable)
        if (teacherId != null && teacherId > 0) {
            userRepo.findById(teacherId).ifPresent(course::setTeacher);
        } else {
            course.setTeacher(null);
        }

        courseRepo.save(course);
        ra.addFlashAttribute("successMsg",
            id != null ? "Cập nhật khóa học thành công!" : "Thêm khóa học thành công!");
        return "redirect:/admin/courses";
    }

    // ── POST xóa ──────────────────────────────────────────────
    @PostMapping("/delete/{id}")
    @Transactional
    public String delete(@PathVariable int id, RedirectAttributes ra) {
        if (courseRepo.countClassesByCourseId(id) > 0) {
            // Có lớp đang dùng → soft delete (ẩn đi)
            courseRepo.deactivate(id);
            ra.addFlashAttribute("errorMsg",
                "Đang có lớp học sử dụng khóa này — đã ẩn thay vì xóa hẳn.");
        } else {
            courseRepo.deleteById(id);
            ra.addFlashAttribute("successMsg", "Đã xóa khóa học.");
        }
        return "redirect:/admin/courses";
    }
}

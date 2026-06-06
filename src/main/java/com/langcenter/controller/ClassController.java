package com.langcenter.controller;

import com.langcenter.model.SchoolClass;
import com.langcenter.repository.CourseRepository;
import com.langcenter.repository.SchoolClassRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/classes")
public class ClassController {

    private final SchoolClassRepository classRepo;
    private final CourseRepository      courseRepo;

    public ClassController(SchoolClassRepository classRepo, CourseRepository courseRepo) {
        this.classRepo  = classRepo;
        this.courseRepo = courseRepo;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String status, Model model) {
        List<SchoolClass> classes = (status != null && !status.isBlank())
            ? classRepo.findByStatusOrderByIdDesc(status)
            : classRepo.findAllByOrderByIdDesc();
        model.addAttribute("classes",      classes);
        model.addAttribute("filterStatus", status);
        return "admin/class-list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
       // model.addAttribute("classObj", new SchoolClass());
        model.addAttribute("courses",  courseRepo.findByActiveTrueOrderByIdDesc());
        return "admin/class-form";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable int id, Model model, RedirectAttributes ra) {
        Optional<SchoolClass> opt = classRepo.findById(id);
        if (opt.isEmpty()) { ra.addFlashAttribute("errorMsg", "Không tìm thấy lớp."); return "redirect:/admin/classes"; }
        model.addAttribute("classObj", opt.get());
        model.addAttribute("courses",  courseRepo.findByActiveTrueOrderByIdDesc());
        return "admin/class-form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer id,
                       @RequestParam int courseId,
                       @RequestParam String className,
                       @RequestParam String startDate,
                       @RequestParam String endDate,
                       @RequestParam String status,
                       RedirectAttributes ra) {
        SchoolClass cl = (id != null) ? classRepo.findById(id).orElse(new SchoolClass()) : new SchoolClass();
        courseRepo.findById(courseId).ifPresent(cl::setCourse);
        cl.setClassName(className);
        cl.setStartDate(startDate);
        cl.setEndDate(endDate);
        cl.setStatus(status);
        classRepo.save(cl);
        ra.addFlashAttribute("successMsg", id != null ? "Cập nhật lớp thành công!" : "Thêm lớp thành công!");
        return "redirect:/admin/classes";
    }

    @PostMapping("/delete/{id}")
    @Transactional
    public String delete(@PathVariable int id, RedirectAttributes ra) {
        if (classRepo.countEnrollmentsByClassId(id) > 0) {
            ra.addFlashAttribute("errorMsg", "Không thể xóa — lớp đang có học viên đăng ký.");
        } else {
            classRepo.deleteById(id);
            ra.addFlashAttribute("successMsg", "Đã xóa lớp học.");
        }
        return "redirect:/admin/classes";
    }
}
package com.langcenter.controller;

import com.langcenter.model.*;
import com.langcenter.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/grades")
public class GradeController {

    private final GradeRepository gradeRepo;
    private final EnrollmentRepository enrollRepo;
    private final SchoolClassRepository classRepo;
    private final GradeCategoryRepository categoryRepo;

    public GradeController(GradeRepository gradeRepo, EnrollmentRepository enrollRepo, 
                           SchoolClassRepository classRepo, GradeCategoryRepository categoryRepo) {
        this.gradeRepo = gradeRepo;
        this.enrollRepo = enrollRepo;
        this.classRepo = classRepo;
        this.categoryRepo = categoryRepo;
    }

    @GetMapping
    public String list(@RequestParam(required = false) Integer classId, Model model) {
        model.addAttribute("allClasses", classRepo.findAllByOrderByIdDesc());
        List<GradeCategory> categories = categoryRepo.findByIsActiveTrue();
        model.addAttribute("categories", categories);

        if (classId != null) {
            List<Grade> grades = gradeRepo.findByClassId(classId);
            List<Enrollment> students = enrollRepo.findActiveStudentsInClass(classId);
            model.addAttribute("grades", grades);
            model.addAttribute("students", students);
            model.addAttribute("selectedClassId", classId);

            List<Map<String, Object>> summaryList = new ArrayList<>();
            for (Enrollment en : students) {
                List<Grade> studentGrades = grades.stream()
                        .filter(g -> g.getEnrollment() != null && g.getEnrollment().getId() == en.getId())
                        .collect(Collectors.toList());

                double totalWeightedScore = 0;
                int totalCoefficient = 0;

                for (Grade g : studentGrades) {
                    int coeff = categories.stream()
                            .filter(c -> c.getName().equals(g.getExamName()))
                            .findFirst().map(GradeCategory::getCoefficient).orElse(1);
                    double score10 = (g.getScore() / g.getMaxScore()) * 10;
                    totalWeightedScore += (score10 * coeff);
                    totalCoefficient += coeff;
                }

                double avg = (totalCoefficient == 0) ? 0 : Math.round((totalWeightedScore / totalCoefficient) * 10.0) / 10.0;
                String rank = (avg >= 8.0) ? "Giỏi" : (avg >= 6.5) ? "Khá" : (avg >= 5.0) ? "Trung bình" : "Yếu";
                String badge = (avg >= 8.0) ? "bg-success" : (avg >= 6.5) ? "bg-primary" : (avg >= 5.0) ? "bg-warning" : "bg-danger";

                Map<String, Object> sumMap = new HashMap<>();
                sumMap.put("studentName", en.getStudent().getFullName());
                sumMap.put("avg", avg);
                sumMap.put("rank", rank);
                sumMap.put("badge", badge);
                summaryList.add(sumMap);
            }
            model.addAttribute("summary", summaryList);
        }
        return "admin/grade-manage";
    }

    // Các hàm save, save-batch, delete giữ nguyên logic đã làm việc...
    @PostMapping("/save-batch")
    @Transactional
    public String saveBatch(@RequestParam int classId, @RequestParam int gradeCategoryId,
                            @RequestParam("enrollmentIds") List<Integer> enrollmentIds,
                            @RequestParam("scores") List<Double> scores, RedirectAttributes ra) {
        String examName = categoryRepo.findById(gradeCategoryId).map(GradeCategory::getName).orElse("Bài kiểm tra");
        for (int i = 0; i < enrollmentIds.size(); i++) {
            if (scores.get(i) == null) continue;
            Grade g = new Grade();
            enrollRepo.findById(enrollmentIds.get(i)).ifPresent(g::setEnrollment);
            g.setExamName(examName);
            g.setScore(scores.get(i));
            g.setMaxScore(10.0);
            gradeRepo.save(g);
        }
        return "redirect:/admin/grades?classId=" + classId;
    }
}
package com.langcenter.controller;

import com.langcenter.model.*;
import com.langcenter.repository.*;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/admin/grades")
public class ExportController {
    
    private final GradeRepository gradeRepo;
    private final EnrollmentRepository enrollRepo;
    private final GradeCategoryRepository catRepo;

    public ExportController(GradeRepository gr, EnrollmentRepository er, GradeCategoryRepository cr) {
        this.gradeRepo = gr; this.enrollRepo = er; this.catRepo = cr;
    }

    @GetMapping("/export/{classId}")
    public void exportToExcel(@PathVariable int classId, HttpServletResponse response) throws IOException {
        List<Grade> grades = gradeRepo.findByClassId(classId);
        List<Enrollment> students = enrollRepo.findActiveStudentsInClass(classId);
        List<GradeCategory> cats = catRepo.findByIsActiveTrue();

        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("BangDiem");

        // Tạo tiêu đề
        Row header = sheet.createRow(0);
        header.createCell(0).setCellValue("Học viên");
        for (int i = 0; i < cats.size(); i++) {
            header.createCell(i + 1).setCellValue(cats.get(i).getName());
        }

        // Đổ dữ liệu
        int rowIdx = 1;
        for (Enrollment en : students) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(en.getStudent().getFullName());
            for (int i = 0; i < cats.size(); i++) {
                String catName = cats.get(i).getName();
                double score = grades.stream().filter(g -> g.getEnrollment().getId() == en.getId() && g.getExamName().equals(catName))
                                     .mapToDouble(Grade::getScore).findFirst().orElse(0.0);
                row.createCell(i + 1).setCellValue(score);
            }
        }

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=BangDiem.xlsx");
        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
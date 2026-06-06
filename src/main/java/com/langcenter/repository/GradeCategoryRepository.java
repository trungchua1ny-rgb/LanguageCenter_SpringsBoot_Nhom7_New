package com.langcenter.repository;

import com.langcenter.model.GradeCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface GradeCategoryRepository extends JpaRepository<GradeCategory, Integer> {

    /** Lấy tất cả loại bài thi đang hoạt động, dùng cho dropdown */
    List<GradeCategory> findByIsActiveTrue();
}
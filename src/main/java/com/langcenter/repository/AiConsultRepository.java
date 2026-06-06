package com.langcenter.repository;

import com.langcenter.model.AiConsult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AiConsultRepository extends JpaRepository<AiConsult, Integer> {

    // Lấy 20 lịch sử gần nhất của 1 student
    List<AiConsult> findTop20ByStudentIdOrderByCreatedAtDesc(int studentId);
}

package com.langcenter.repository;

import com.langcenter.model.Grade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Integer> {

    @Query("SELECT g FROM Grade g JOIN FETCH g.enrollment e " +
           "JOIN FETCH e.student JOIN FETCH e.schoolClass " +
           "WHERE e.schoolClass.id = :classId ORDER BY e.student.fullName, g.examDate")
    List<Grade> findByClassId(int classId);

    // ✅ Đổi từ findByEnrollmentId → findByEnrollment_Id
    List<Grade> findByEnrollment_IdOrderByExamDate(int enrollmentId);

    @Query("SELECT g FROM Grade g JOIN FETCH g.enrollment e " +
           "JOIN FETCH e.schoolClass sc JOIN FETCH sc.course " +
           "WHERE e.student.id = :studentId ORDER BY sc.className, g.examDate")
    List<Grade> findByStudentId(int studentId);

    @Query("SELECT g FROM Grade g JOIN g.enrollment e " +
           "WHERE e.student.id = :studentId AND e.schoolClass.id = :classId " +
           "ORDER BY g.examDate")
    List<Grade> findByStudentAndClass(int studentId, int classId);
}
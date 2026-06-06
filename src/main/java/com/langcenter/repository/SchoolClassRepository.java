package com.langcenter.repository;

import com.langcenter.model.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Integer> {

    List<SchoolClass> findAllByOrderByIdDesc();

    List<SchoolClass> findByStatusOrderByIdDesc(String status);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.schoolClass.id = :classId")
    long countEnrollmentsByClassId(int classId);

    List<SchoolClass> findByStatusInOrderByStartDateAsc(List<String> statuses);

    long countByStatus(String status);
}

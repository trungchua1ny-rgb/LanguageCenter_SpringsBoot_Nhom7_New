package com.langcenter.repository;

import com.langcenter.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Integer> {

    List<Course> findAllByOrderByIdDesc();

    List<Course> findByActiveTrueOrderByIdDesc();

    @Modifying
    @Query("UPDATE Course c SET c.active = false WHERE c.id = :id")
    int deactivate(int id);

    @Query("SELECT COUNT(sc) FROM SchoolClass sc WHERE sc.course.id = :courseId")
    long countClassesByCourseId(int courseId);

    long countByActiveTrue();
}

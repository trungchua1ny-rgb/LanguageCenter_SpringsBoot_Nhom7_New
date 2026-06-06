package com.langcenter.repository;

import com.langcenter.model.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Integer> {

    List<Schedule> findBySchoolClassIdOrderByDayOfWeekAscStartTimeAsc(int classId);

    @Query("SELECT s FROM Schedule s JOIN FETCH s.schoolClass sc " +
           "JOIN Enrollment e ON e.schoolClass.id = sc.id " +
           "WHERE e.student.id = :studentId AND e.paymentStatus = 'paid' " +
           "AND sc.status IN ('ongoing', 'upcoming')")
    List<Schedule> findByStudentId(@Param("studentId") int studentId);

    // Dùng s.room.id để đếm xung đột thay vì s.roomId
    @Query("SELECT COUNT(s) FROM Schedule s " +
           "WHERE s.room.id = :roomId AND s.dayOfWeek = :day " +
           "AND s.startTime < :endTime AND s.endTime > :startTime AND s.id != :excludeId")
    long countConflicts(@Param("roomId") int roomId, 
                        @Param("day") String day, 
                        @Param("startTime") String startTime, 
                        @Param("endTime") String endTime, 
                        @Param("excludeId") int excludeId);
}
package com.langcenter.repository;

import com.langcenter.model.Enrollment;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Integer> {

    // Tìm tất cả các bản ghi đăng ký thuộc một lớp học
    @Query("SELECT e FROM Enrollment e WHERE e.schoolClass.id = :classId")
    List<Enrollment> findByClassId(@Param("classId") int classId);

    // Lấy danh sách đăng ký của học viên, bao gồm thông tin chi tiết khóa học/cấp độ
    @Query("SELECT e FROM Enrollment e " +
           "JOIN FETCH e.schoolClass sc JOIN FETCH sc.course co JOIN FETCH co.level " +
           "WHERE e.student.id = :studentId AND e.paymentStatus != 'cancelled' " +
           "ORDER BY e.enrolledDate DESC")
    List<Enrollment> findMyEnrollments(@Param("studentId") int studentId);

    // Kiểm tra xem học viên đã đăng ký vào lớp này chưa (trừ trạng thái đã hủy)
    boolean existsByStudentIdAndSchoolClassIdAndPaymentStatusNot(
            int studentId, int classId, String status);

    // Đếm số lượng học viên đang đăng ký hợp lệ trong 1 lớp
    @Query("SELECT COUNT(e) FROM Enrollment e " +
           "WHERE e.schoolClass.id = :classId AND e.paymentStatus != 'cancelled'")
    long countActiveByClassId(@Param("classId") int classId);

    // Lấy tất cả đăng ký để hiển thị trang admin
    @Query("SELECT e FROM Enrollment e " +
           "JOIN FETCH e.student JOIN FETCH e.schoolClass sc " +
           "JOIN FETCH sc.course co JOIN FETCH co.level " +
           "WHERE e.paymentStatus != 'cancelled' ORDER BY e.enrolledDate DESC")
    List<Enrollment> findAllForAdmin();
    
    // Đếm số đăng ký của học viên theo trạng thái thanh toán
    long countByStudentIdAndPaymentStatus(int studentId, String paymentStatus);

    // Lọc đăng ký theo trạng thái (pending, paid, refunded)
    @Query("SELECT e FROM Enrollment e " +
           "JOIN FETCH e.student JOIN FETCH e.schoolClass sc " +
           "JOIN FETCH sc.course co JOIN FETCH co.level " +
           "WHERE e.paymentStatus = :status ORDER BY e.enrolledDate DESC")
    List<Enrollment> findByStatusForAdmin(@Param("status") String status);

    // Đếm số lượng đăng ký theo trạng thái thanh toán
    long countByPaymentStatus(String paymentStatus);

    // Lấy các đăng ký gần nhất (hỗ trợ phân trang)
    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student JOIN FETCH e.schoolClass " +
           "ORDER BY e.enrolledDate DESC")
    List<Enrollment> findRecentEnrollments(Pageable pageable);

    // Lấy đăng ký của học viên (không kèm chi tiết sâu như findMyEnrollments)
    @Query("SELECT e FROM Enrollment e " +
           "JOIN FETCH e.schoolClass sc JOIN FETCH sc.course " +
           "WHERE e.student.id = :studentId AND e.paymentStatus != 'cancelled' " +
           "ORDER BY e.enrolledDate DESC")
    List<Enrollment> findByStudentId(@Param("studentId") int studentId);
    
    // Lấy danh sách học viên đang hoạt động trong lớp
    @Query("SELECT e FROM Enrollment e JOIN FETCH e.student WHERE e.schoolClass.id = :classId AND e.paymentStatus = 'paid'")
    List<Enrollment> findActiveStudentsInClass(@Param("classId") int classId);
    
}
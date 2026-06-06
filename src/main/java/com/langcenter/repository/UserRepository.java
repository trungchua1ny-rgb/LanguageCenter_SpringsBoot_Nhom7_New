package com.langcenter.repository;

import com.langcenter.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {

    Optional<User> findByUsername(String username);

    List<User> findByRoleOrderByCreatedAtDesc(String role);

    @Query("SELECT u FROM User u WHERE u.role = 'student' " +
           "AND (u.fullName LIKE %:kw% OR u.email LIKE %:kw% OR u.username LIKE %:kw%)")
    List<User> searchStudents(String kw);

    @Modifying
    @Query("UPDATE User u SET u.isActive = NOT u.isActive WHERE u.id = :id AND u.role = 'student'")
    int toggleActive(int id);

    List<User> findByRoleAndIsActiveTrueOrderByFullName(String role);

    long countByRole(String role);
}

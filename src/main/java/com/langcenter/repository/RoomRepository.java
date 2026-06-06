package com.langcenter.repository;

import com.langcenter.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Integer> {
    // Không cần viết SQL, Spring Boot tự động lo hết!
}
package com.langcenter.repository;

import com.langcenter.model.Level;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LevelRepository extends JpaRepository<Level, Integer> {
    List<Level> findAllByOrderBySortOrderAsc();
}

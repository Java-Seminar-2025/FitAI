package com.fitai.fitai.repository;

import com.fitai.fitai.model.WorkoutHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface WorkoutHistoryRepository extends JpaRepository<WorkoutHistory, Integer> {

   List<WorkoutHistory> findByUserUsernameAndCompletedAtAfter(String username, LocalDateTime since);
}
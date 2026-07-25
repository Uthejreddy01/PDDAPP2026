package com.oralrehab.backend.repository;

import com.oralrehab.backend.model.DailyLog;
import com.oralrehab.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DailyLogRepository extends JpaRepository<DailyLog, UUID> {

    // All logs for a user, ordered newest first
    List<DailyLog> findByUserOrderByDateDesc(User user);

    // All logs for a user by UUID
    List<DailyLog> findByUserId(UUID userId);

    // For reporting: all logs ordered chronologically
    List<DailyLog> findByUserIdOrderByDateAsc(UUID userId);

    // Latest 3 logs — used by the adaptive algorithm's trend computation
    List<DailyLog> findTop3ByUserOrderByDateDesc(User user);

    // Most recent single log — used by Android HomeScreen to display today's plan
    Optional<DailyLog> findTopByUserOrderByDateDesc(User user);
}

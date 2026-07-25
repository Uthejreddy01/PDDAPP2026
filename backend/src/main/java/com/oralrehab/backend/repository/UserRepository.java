package com.oralrehab.backend.repository;

import com.oralrehab.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    Optional<User> findByEmail(String email);

    List<User> findByDoctorId(UUID doctorId);

    List<User> findByCaretakerId(UUID caretakerId);
}

package org.cyberasap.vibes.repository;

import org.cyberasap.vibes.domain.entity.VerificationAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IVerificationAttemptRepository extends JpaRepository<VerificationAttempt, Long> {
    Optional<VerificationAttempt> findByUser_Email(String email);
}

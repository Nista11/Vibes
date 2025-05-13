package org.cyberasap.vibes.repository;

import org.cyberasap.vibes.domain.entity.Authority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IAuthorityRepository extends JpaRepository<Authority, Long> {
    Optional<Authority> findAuthorityByRole(String role);
}

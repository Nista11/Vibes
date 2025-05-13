package org.cyberasap.vibes.repository;

import org.cyberasap.vibes.domain.entity.UserInfo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IUserInfoRepository extends JpaRepository<UserInfo, Long> {
    boolean existsByEmail(String email);
    Optional<UserInfo> findByEmail(String email);
}

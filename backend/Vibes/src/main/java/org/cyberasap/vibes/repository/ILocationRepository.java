package org.cyberasap.vibes.repository;

import org.cyberasap.vibes.domain.entity.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ILocationRepository extends JpaRepository<Location, Long> {
    Boolean existsByName(String name);
    Boolean existsByAddress(String address);
}

package org.cyberasap.vibes.repository;

import org.cyberasap.vibes.domain.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IEventRepository extends JpaRepository<Event, Long> {
    List<Event> findAllByLocation_UserInfo_Email(String email);
    List<Event> findAllByLocation_Name(String name);
}

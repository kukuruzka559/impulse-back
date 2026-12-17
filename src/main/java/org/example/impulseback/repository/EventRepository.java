package org.example.impulseback.repository;

import org.example.impulseback.entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
    Page<Event> findByAuthorId(Long id, Pageable pageable);

    Page<Event> findByParticipantsId(Long id, Pageable pageable);
}

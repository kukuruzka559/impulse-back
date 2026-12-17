package org.example.impulseback.repository;
import org.example.impulseback.entity.Event; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.domain.*;
public interface EventRepository extends JpaRepository<Event,Long> { Page<Event> findByAuthorId(Long id,Pageable pageable); Page<Event> findByParticipantsId(Long id,Pageable pageable); }

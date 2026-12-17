package org.example.impulseback.repository;
import org.example.impulseback.entity.Message; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.domain.*;
public interface MessageRepository extends JpaRepository<Message,Long>{Page<Message> findByChatIdOrderByCreatedAtDesc(Long chat,Pageable p);}

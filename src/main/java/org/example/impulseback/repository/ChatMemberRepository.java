package org.example.impulseback.repository;
import org.example.impulseback.entity.ChatMember; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface ChatMemberRepository extends JpaRepository<ChatMember,Long>{boolean existsByChatIdAndUserId(Long c,Long u);Optional<ChatMember> findByChatIdAndUserId(Long c,Long u);List<ChatMember> findByChatId(Long c);}

package org.example.impulseback.repository;
import org.example.impulseback.entity.News; import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.domain.*;
public interface NewsRepository extends JpaRepository<News,Long>{Page<News> findByAuthorId(Long id,Pageable p);}

package org.example.impulseback.repository;

import org.example.impulseback.entity.News;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsRepository extends JpaRepository<News, Long> {
    Page<News> findByAuthorId(Long id, Pageable p);
}

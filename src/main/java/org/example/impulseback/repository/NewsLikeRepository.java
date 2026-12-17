package org.example.impulseback.repository;

import org.example.impulseback.entity.NewsLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NewsLikeRepository extends JpaRepository<NewsLike, Long> {
    boolean existsByUserIdAndNewsId(Long user, Long news);

    java.util.Optional<NewsLike> findByUserIdAndNewsId(Long user, Long news);
}

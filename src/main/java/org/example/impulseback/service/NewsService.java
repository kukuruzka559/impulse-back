package org.example.impulseback.service;

import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.CommentRequest;
import org.example.impulseback.dto.request.NewsRequest;
import org.example.impulseback.dto.response.CommentResponse;
import org.example.impulseback.dto.response.NewsResponse;
import org.example.impulseback.entity.Comment;
import org.example.impulseback.entity.News;
import org.example.impulseback.entity.NewsLike;
import org.example.impulseback.entity.User;
import org.example.impulseback.exception.ConflictException;
import org.example.impulseback.exception.ForbiddenException;
import org.example.impulseback.exception.ResourceNotFoundException;
import org.example.impulseback.repository.CommentRepository;
import org.example.impulseback.repository.NewsLikeRepository;
import org.example.impulseback.repository.NewsRepository;
import org.example.impulseback.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class NewsService {
    private final NewsRepository news;
    private final UserRepository users;
    private final CommentRepository comments;
    private final NewsLikeRepository likes;
    private final FileStorageService fileStorage;

    @Transactional
    public NewsResponse create(Long uid, NewsRequest r) {
        News n = new News();
        n.setTitle(r.title());
        n.setContent(r.content());
        n.setImageUrl(r.imageUrl());
        n.setAuthor(user(uid));
        return dto(news.save(n));
    }

    @Transactional(readOnly = true)
    public Page<NewsResponse> list(Pageable p) {
        return news.findAll(p).map(this::dto);
    }

    @Transactional(readOnly = true)
    public Page<NewsResponse> authored(Long uid, Pageable p) {
        return news.findByAuthorId(uid, p).map(this::dto);
    }

    @Transactional(readOnly = true)
    public NewsResponse get(Long id) {
        return dto(findNews(id));
    }

    @Transactional
    public NewsResponse update(Long uid, Long id, NewsRequest r) {
        News n = owned(uid, id);
        n.setTitle(r.title());
        n.setContent(r.content());
        n.setImageUrl(r.imageUrl());
        return dto(n);
    }

    @Transactional
    public NewsResponse uploadCover(Long uid, Long id, MultipartFile file) {
        News post = owned(uid, id);
        post.setImageUrl(fileStorage.storeImage(file, "news"));
        return dto(post);
    }

    @Transactional
    public void delete(Long uid, Long id) {
        news.delete(owned(uid, id));
    }

    @Transactional
    public void like(Long uid, Long id) {
        News n = findNews(id);
        if (likes.existsByUserIdAndNewsId(uid, id)) throw new ConflictException("Already liked");
        NewsLike l = new NewsLike();
        l.setNews(n);
        l.setUser(user(uid));
        likes.save(l);
    }

    @Transactional
    public void unlike(Long uid, Long id) {
        likes.findByUserIdAndNewsId(uid, id).ifPresent(likes::delete);
    }

    @Transactional(readOnly = true)
    public Page<CommentResponse> comments(Long id, Pageable p) {
        findNews(id);
        return comments.findByNewsId(id, p).map(c -> new CommentResponse(c.getId(), c.getContent(), c.getCreatedAt(), c.getAuthor().getId(), id));
    }

    @Transactional
    public CommentResponse addComment(Long uid, Long id, CommentRequest r) {
        Comment c = new Comment();
        c.setNews(findNews(id));
        c.setAuthor(user(uid));
        c.setContent(r.content());
        c = comments.save(c);
        return new CommentResponse(c.getId(), c.getContent(), c.getCreatedAt(), uid, id);
    }

    @Transactional
    public void deleteComment(Long uid, Long id) {
        Comment c = comments.findById(id).orElseThrow(() -> new ResourceNotFoundException("Comment not found"));
        if (!c.getAuthor().getId().equals(uid)) throw new ForbiddenException("Only the author can delete this comment");
        comments.delete(c);
    }

    private NewsResponse dto(News n) {
        return new NewsResponse(n.getId(), n.getTitle(), n.getContent(), n.getImageUrl(), n.getCreatedAt(), n.getAuthor().getId(), n.getLikes().size(), n.getComments().size());
    }

    private News owned(Long uid, Long id) {
        News n = findNews(id);
        if (!n.getAuthor().getId().equals(uid)) throw new ForbiddenException("Only the author can manage this post");
        return n;
    }

    private News findNews(Long id) {
        return news.findById(id).orElseThrow(() -> new ResourceNotFoundException("News not found"));
    }

    private User user(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

package org.example.impulseback.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.CommentRequest;
import org.example.impulseback.dto.request.NewsRequest;
import org.example.impulseback.dto.response.CommentResponse;
import org.example.impulseback.dto.response.NewsResponse;
import org.example.impulseback.service.NewsService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/news")
@RequiredArgsConstructor
public class NewsController {
    private final NewsService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NewsResponse create(@Valid @RequestBody NewsRequest r, HttpSession s) {
        return service.create(uid(s), r);
    }

    @GetMapping
    public Page<NewsResponse> list(@PageableDefault(size = 20) Pageable p) {
        return service.list(p);
    }

    @GetMapping("/{id}")
    public NewsResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/{id}")
    public NewsResponse update(@PathVariable Long id, @Valid @RequestBody NewsRequest r, HttpSession s) {
        return service.update(uid(s), id, r);
    }

    @PostMapping(value = "/{id}/cover", consumes = "multipart/form-data")
    public NewsResponse uploadCover(@PathVariable Long id, @RequestPart("file") MultipartFile file, HttpSession s) {
        return service.uploadCover(uid(s), id, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession s) {
        service.delete(uid(s), id);
    }

    @GetMapping("/users/{id}")
    public Page<NewsResponse> authored(@PathVariable Long id, @PageableDefault(size = 20) Pageable p) {
        return service.authored(id, p);
    }

    @PostMapping("/{id}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void like(@PathVariable Long id, HttpSession s) {
        service.like(uid(s), id);
    }

    @DeleteMapping("/{id}/likes")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable Long id, HttpSession s) {
        service.unlike(uid(s), id);
    }

    @GetMapping("/{id}/comments")
    public Page<CommentResponse> comments(@PathVariable Long id, @PageableDefault(size = 30) Pageable p) {
        return service.comments(id, p);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse comment(@PathVariable Long id, @Valid @RequestBody CommentRequest r, HttpSession s) {
        return service.addComment(uid(s), id, r);
    }

    @DeleteMapping("/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(@PathVariable Long id, HttpSession s) {
        service.deleteComment(uid(s), id);
    }

    private Long uid(HttpSession s) {
        return (Long) s.getAttribute("userId");
    }
}

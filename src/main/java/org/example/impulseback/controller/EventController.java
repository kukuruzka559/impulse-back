package org.example.impulseback.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.EventRequest;
import org.example.impulseback.dto.response.EventResponse;
import org.example.impulseback.service.EventService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventResponse create(@Valid @RequestBody EventRequest r, HttpSession s) {
        return service.create(uid(s), r);
    }

    @GetMapping
    public Page<EventResponse> list(HttpSession s, @PageableDefault(size = 20) Pageable p) {
        return service.list(uid(s), p);
    }

    @GetMapping("/{id}")
    public EventResponse get(@PathVariable Long id, HttpSession s) {
        return service.get(uid(s), id);
    }

    @PutMapping("/{id}")
    public EventResponse update(@PathVariable Long id, @Valid @RequestBody EventRequest r, HttpSession s) {
        return service.update(uid(s), id, r);
    }

    @PostMapping(value = "/{id}/cover", consumes = "multipart/form-data")
    public EventResponse uploadCover(@PathVariable Long id, @RequestPart("file") MultipartFile file, HttpSession s) {
        return service.uploadCover(uid(s), id, file);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, HttpSession s) {
        service.delete(uid(s), id);
    }

    @PostMapping("/{id}/join")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void join(@PathVariable Long id, HttpSession s) {
        service.join(uid(s), id);
    }

    @DeleteMapping("/{id}/join")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable Long id, HttpSession s) {
        service.leave(uid(s), id);
    }

    @GetMapping("/users/{userId}")
    public Page<EventResponse> authored(@PathVariable Long userId, HttpSession s, @PageableDefault(size = 20) Pageable p) {
        return service.authored(uid(s), userId, p);
    }

    @GetMapping("/users/{userId}/joined")
    public Page<EventResponse> joined(@PathVariable Long userId, HttpSession s, @PageableDefault(size = 20) Pageable p) {
        return service.participating(uid(s), userId, p);
    }

    private Long uid(HttpSession s) {
        return (Long) s.getAttribute("userId");
    }
}

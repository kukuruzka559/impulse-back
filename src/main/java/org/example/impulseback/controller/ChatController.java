package org.example.impulseback.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.ChatRequest;
import org.example.impulseback.dto.request.ChatUpdateRequest;
import org.example.impulseback.dto.request.MessageRequest;
import org.example.impulseback.dto.response.ChatResponse;
import org.example.impulseback.dto.response.MessageResponse;
import org.example.impulseback.service.ChatService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URI;

import java.util.List;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {
    private final ChatService service;

    @GetMapping
    public List<ChatResponse> list(HttpSession s) {
        return service.list(uid(s));
    }

    @PostMapping("/private/{userId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse privateChat(@PathVariable Long userId, HttpSession s) {
        return service.privateChat(uid(s), userId);
    }

    @PostMapping("/groups")
    @ResponseStatus(HttpStatus.CREATED)
    public ChatResponse group(@Valid @RequestBody ChatRequest r, HttpSession s) {
        return service.group(uid(s), r);
    }

    @GetMapping("/{id}")
    public ChatResponse get(@PathVariable Long id, HttpSession s) {
        return service.get(uid(s), id);
    }

    @PutMapping("/{id}")
    public ChatResponse updateGroup(@PathVariable Long id, @Valid @RequestBody ChatUpdateRequest request, HttpSession s) {
        return service.updateGroup(uid(s), id, request);
    }
    @GetMapping("/{id}/image")
    public ResponseEntity<Void> image(@PathVariable Long id, HttpSession s) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, service.getImageUrl(uid(s), id))
                .build();
    }

    @PostMapping(value = "/{id}/image", consumes = "multipart/form-data")
    public ChatResponse uploadImage(@PathVariable Long id, @RequestPart("file") MultipartFile file, HttpSession s) {
        return service.uploadImage(uid(s), id, file);
    }

    @PostMapping("/{id}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void add(@PathVariable Long id, @PathVariable Long userId, HttpSession s) {
        service.addMember(uid(s), id, userId);
    }

    @DeleteMapping("/{id}/members/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@PathVariable Long id, @PathVariable Long userId, HttpSession s) {
        service.removeMember(uid(s), id, userId);
    }

    @DeleteMapping("/{id}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void leave(@PathVariable Long id, HttpSession s) {
        service.leave(uid(s), id);
    }

    @GetMapping("/{id}/messages")
    public Page<MessageResponse> history(@PathVariable Long id, HttpSession s, @PageableDefault(size = 50) Pageable p) {
        return service.history(uid(s), id, p);
    }

    @PostMapping("/{id}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse send(@PathVariable Long id, @Valid @RequestBody MessageRequest r, HttpSession s) {
        return service.send(uid(s), id, r);
    }

    @DeleteMapping("/messages/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMessage(@PathVariable Long id, HttpSession s) {
        service.deleteMessage(uid(s), id);
    }

    private Long uid(HttpSession s) {
        return (Long) s.getAttribute("userId");
    }
}

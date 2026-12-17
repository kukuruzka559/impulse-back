package org.example.impulseback.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.ProfileRequest;
import org.example.impulseback.dto.response.UserResponse;
import org.example.impulseback.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService service;

    @GetMapping
    public Page<UserResponse> search(@RequestParam(defaultValue = "") String q, @PageableDefault(size = 20) Pageable p) {
        return service.search(q, p);
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/me")
    public UserResponse update(@Valid @RequestBody ProfileRequest r, HttpSession s) {
        return service.update(uid(s), r);
    }

    @PostMapping(value = "/me/avatar", consumes = "multipart/form-data")
    public UserResponse uploadAvatar(@RequestPart("file") MultipartFile file, HttpSession s) {
        return service.uploadAvatar(uid(s), file);
    }

    @GetMapping("/{id}/followers")
    public java.util.List<UserResponse> followers(@PathVariable Long id) {
        return service.follows(id, true);
    }

    @GetMapping("/{id}/following")
    public java.util.List<UserResponse> following(@PathVariable Long id) {
        return service.follows(id, false);
    }

    @PostMapping("/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void follow(@PathVariable Long id, HttpSession s) {
        service.follow(uid(s), id);
    }

    @DeleteMapping("/{id}/follow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(@PathVariable Long id, HttpSession s) {
        service.unfollow(uid(s), id);
    }

    private Long uid(HttpSession s) {
        return (Long) s.getAttribute("userId");
    }
}

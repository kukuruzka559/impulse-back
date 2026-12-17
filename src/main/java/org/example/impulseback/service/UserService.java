package org.example.impulseback.service;

import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.ProfileRequest;
import org.example.impulseback.dto.response.UserResponse;
import org.example.impulseback.entity.User;
import org.example.impulseback.exception.ConflictException;
import org.example.impulseback.exception.ResourceNotFoundException;
import org.example.impulseback.mapper.UserMapper;
import org.example.impulseback.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;
    private final UserMapper mapper;
    private final FileStorageService fileStorage;

    @Transactional(readOnly = true)
    public Page<UserResponse> search(String query, Pageable p) {
        return users.findAllByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(query, query, p).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return mapper.toResponse(find(id));
    }

    @Transactional
    public UserResponse update(Long id, ProfileRequest r) {
        User u = find(id);
        if (r.email() != null && !r.email().equals(u.getEmail()) && users.existsByEmail(r.email()))
            throw new ConflictException("Email already registered");
        u.setFirstName(r.firstName());
        u.setLastName(r.lastName());
        u.setEmail(r.email());
        u.setAvatarUrl(r.avatarUrl());
        u.setDescription(r.description());
        return mapper.toResponse(u);
    }

    @Transactional
    public UserResponse uploadAvatar(Long id, MultipartFile file) {
        User user = find(id);
        user.setAvatarUrl(fileStorage.storeImage(file, "avatars"));
        return mapper.toResponse(user);
    }

    @Transactional
    public void follow(Long current, Long target) {
        if (current.equals(target)) throw new ConflictException("Cannot follow yourself");
        find(current).getFollowing().add(find(target));
    }

    @Transactional
    public void unfollow(Long current, Long target) {
        find(current).getFollowing().remove(find(target));
    }

    @Transactional(readOnly = true)
    public java.util.List<UserResponse> follows(Long id, boolean followers) {
        User u = find(id);
        return (followers ? u.getFollowers() : u.getFollowing()).stream().map(mapper::toResponse).toList();
    }

    private User find(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

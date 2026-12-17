package org.example.impulseback.service;

import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.EventRequest;
import org.example.impulseback.dto.response.EventResponse;
import org.example.impulseback.entity.Event;
import org.example.impulseback.entity.EventVisibility;
import org.example.impulseback.entity.User;
import org.example.impulseback.exception.BadRequestException;
import org.example.impulseback.exception.ConflictException;
import org.example.impulseback.exception.ForbiddenException;
import org.example.impulseback.exception.ResourceNotFoundException;
import org.example.impulseback.mapper.EventMapper;
import org.example.impulseback.repository.EventRepository;
import org.example.impulseback.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class EventService {
    private final EventRepository events;
    private final UserRepository users;
    private final EventMapper mapper;
    private final FileStorageService fileStorage;

    @Transactional
    public EventResponse create(Long uid, EventRequest r) {
        Event e = new Event();
        apply(e, r);
        e.setAuthor(user(uid));
        return mapper.toResponse(events.save(e));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> list(Long uid, Pageable p) {
        return events.findAll(p).map(e -> {
            if (!canSee(e, uid)) throw new ForbiddenException("Event is not available");
            return mapper.toResponse(e);
        });
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long uid, Long id) {
        Event e = event(id);
        if (!canSee(e, uid)) throw new ForbiddenException("Event is not available");
        return mapper.toResponse(e);
    }

    @Transactional
    public EventResponse update(Long uid, Long id, EventRequest r) {
        Event e = owned(uid, id);
        apply(e, r);
        return mapper.toResponse(e);
    }

    @Transactional
    public EventResponse uploadCover(Long uid, Long id, MultipartFile file) {
        Event event = owned(uid, id);
        event.setImageUrl(fileStorage.storeImage(file, "events"));
        return mapper.toResponse(event);
    }

    @Transactional
    public void delete(Long uid, Long id) {
        events.delete(owned(uid, id));
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> authored(Long uid, Long user, Pageable p) {
        return events.findByAuthorId(user, p).map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<EventResponse> participating(Long uid, Long user, Pageable p) {
        return events.findByParticipantsId(user, p).map(mapper::toResponse);
    }

    @Transactional
    public void join(Long uid, Long id) {
        Event e = event(id);
        if (!canSee(e, uid)) throw new ForbiddenException("Event is not available");
        if (!e.getParticipants().add(user(uid))) throw new ConflictException("Already joined");
    }

    @Transactional
    public void leave(Long uid, Long id) {
        event(id).getParticipants().remove(user(uid));
    }

    private boolean canSee(Event e, Long uid) {
        if (e.getAuthor().getId().equals(uid) || e.getVisibility() == EventVisibility.PUBLIC) return true;
        boolean follows = e.getAuthor().getFollowers().stream().anyMatch(u -> u.getId().equals(uid));
        boolean mutual = follows && e.getAuthor().getFollowing().stream().anyMatch(u -> u.getId().equals(uid));
        return switch (e.getVisibility()) {
            case PRIVATE -> false;
            case FOLLOWERS_AND_FRIENDS -> follows;
            case FRIENDS_ONLY -> mutual;
            case PUBLIC -> true;
        };
    }

    private void apply(Event e, EventRequest r) {
        if (r.endDateTime() != null && r.endDateTime().isBefore(r.startDateTime()))
            throw new BadRequestException("End date must not precede start date");
        e.setTitle(r.title());
        e.setDescription(r.description());
        e.setStartDateTime(r.startDateTime());
        e.setEndDateTime(r.endDateTime());
        e.setAddress(r.address());
        e.setLatitude(r.latitude());
        e.setLongitude(r.longitude());
        e.setImageUrl(r.imageUrl());
        e.setVisibility(r.visibility());
    }

    private Event owned(Long uid, Long id) {
        Event e = event(id);
        if (!e.getAuthor().getId().equals(uid)) throw new ForbiddenException("Only the author can manage this event");
        return e;
    }

    private Event event(Long id) {
        return events.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private User user(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

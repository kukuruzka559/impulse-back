package org.example.impulseback.service;

import lombok.RequiredArgsConstructor;
import org.example.impulseback.dto.request.ChatRequest;
import org.example.impulseback.dto.request.ChatUpdateRequest;
import org.example.impulseback.dto.request.MessageRequest;
import org.example.impulseback.dto.response.ChatResponse;
import org.example.impulseback.dto.response.MessageResponse;
import org.example.impulseback.entity.*;
import org.example.impulseback.exception.BadRequestException;
import org.example.impulseback.exception.ConflictException;
import org.example.impulseback.exception.ForbiddenException;
import org.example.impulseback.exception.ResourceNotFoundException;
import org.example.impulseback.repository.ChatMemberRepository;
import org.example.impulseback.repository.ChatRepository;
import org.example.impulseback.repository.MessageRepository;
import org.example.impulseback.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ChatService {
    private final ChatRepository chats;
    private final ChatMemberRepository members;
    private final MessageRepository messages;
    private final UserRepository users;
    private final FileStorageService fileStorage;

    @Transactional(readOnly = true)
    public List<ChatResponse> list(Long uid) {
        return chats.findDistinctByMembersUserId(uid).stream().map(this::dto).toList();
    }

    @Transactional
    public ChatResponse privateChat(Long uid, Long other) {
        if (uid.equals(other)) {
            for (Chat c : chats.findDistinctByMembersUserId(uid))
                if (c.getType() == ChatType.PRIVATE && members.findByChatId(c.getId()).size() == 1) return dto(c);
            return create(uid, ChatType.PRIVATE, null, null, null, Set.of());
        }
        user(other);
        for (Chat c : chats.findDistinctByMembersUserId(uid))
            if (c.getType() == ChatType.PRIVATE && members.existsByChatIdAndUserId(c.getId(), other)) return dto(c);
        return create(uid, ChatType.PRIVATE, null, null, null, Set.of(other));
    }

    @Transactional
    public ChatResponse group(Long uid, ChatRequest r) {
        return create(uid, ChatType.GROUP, r.title(), r.description(), r.imageUrl(), r.memberIds());
    }

    @Transactional(readOnly = true)
    public ChatResponse get(Long uid, Long id) {
        return dto(memberChat(uid, id));
    }

    @Transactional
    public ChatResponse updateGroup(Long uid, Long id, ChatUpdateRequest request) {
        Chat chat = memberChat(uid, id);
        manager(uid, chat);
        chat.setTitle(request.title().trim());
        return dto(chat);
    }
    @Transactional(readOnly = true)
    public String getImageUrl(Long uid, Long id) {
        String imageUrl = memberChat(uid, id).getImageUrl();
        if (imageUrl == null || imageUrl.isBlank())
            throw new ResourceNotFoundException("Chat image not found");
        return imageUrl;
    }

    @Transactional
    public ChatResponse uploadImage(Long uid, Long id, MultipartFile file) {
        Chat chat = memberChat(uid, id);
        if (chat.getType() != ChatType.GROUP || !chat.getCreator().getId().equals(uid))
            throw new ForbiddenException("Only group creator can update the chat image");
        chat.setImageUrl(fileStorage.storeImage(file, "chats"));
        return dto(chat);
    }

    @Transactional
    public void addMember(Long uid, Long id, Long target) {
        Chat c = memberChat(uid, id);
        manager(uid, c);
        if (members.existsByChatIdAndUserId(id, target)) throw new ConflictException("Already a member");
        add(c, user(target));
    }

    @Transactional
    public void removeMember(Long uid, Long id, Long target) {
        Chat c = memberChat(uid, id);
        manager(uid, c);
        if (target.equals(c.getCreator().getId())) throw new BadRequestException("Creator cannot be removed");
        members.findByChatIdAndUserId(id, target).ifPresent(members::delete);
    }

    @Transactional
    public void leave(Long uid, Long id) {
        Chat c = memberChat(uid, id);
        if (c.getType() != ChatType.GROUP) throw new BadRequestException("Cannot leave a private chat");
        members.findByChatIdAndUserId(id, uid).ifPresent(members::delete);
    }

    @Transactional(readOnly = true)
    public Page<MessageResponse> history(Long uid, Long id, Pageable p) {
        memberChat(uid, id);
        return messages.findByChatIdOrderByCreatedAtDesc(id, p).map(this::messageDto);
    }

    @Transactional
    public MessageResponse send(Long uid, Long id, MessageRequest r) {
        Chat c = memberChat(uid, id);
        Message m = new Message();
        m.setChat(c);
        m.setSender(user(uid));
        m.setContent(r.content());
        m.setAttachmentUrl(r.attachmentUrl());
        return messageDto(messages.save(m));
    }

    @Transactional
    public void deleteMessage(Long uid, Long id) {
        Message m = messages.findById(id).orElseThrow(() -> new ResourceNotFoundException("Message not found"));
        if (!m.getSender().getId().equals(uid)) throw new ForbiddenException("Only sender can delete message");
        messages.delete(m);
    }

    private ChatResponse create(Long uid, ChatType type, String title, String desc, String image, Set<Long> ids) {
        Chat c = new Chat();
        c.setType(type);
        c.setCreator(user(uid));
        c.setTitle(title);
        c.setDescription(desc);
        c.setImageUrl(image);
        c = chats.save(c);
        add(c, user(uid));
        for (Long id : ids) add(c, user(id));
        return dto(c);
    }

    private void add(Chat c, User u) {
        ChatMember m = new ChatMember();
        m.setChat(c);
        m.setUser(u);
        members.save(m);
        c.getMembers().add(m);
    }

    private Chat memberChat(Long uid, Long id) {
        Chat c = chats.findById(id).orElseThrow(() -> new ResourceNotFoundException("Chat not found"));
        if (!members.existsByChatIdAndUserId(id, uid)) throw new ForbiddenException("Not a chat member");
        return c;
    }

    private void manager(Long uid, Chat c) {
        if (c.getType() != ChatType.GROUP || !c.getCreator().getId().equals(uid))
            throw new ForbiddenException("Only group creator can manage members");
    }

    private ChatResponse dto(Chat c) {
        return new ChatResponse(c.getId(), c.getTitle(), c.getDescription(), c.getImageUrl(), c.getType(), c.getCreatedAt(), c.getCreator().getId(), members.findByChatId(c.getId()).stream().map(m -> m.getUser().getId()).toList());
    }

    private MessageResponse messageDto(Message m) {
        return new MessageResponse(m.getId(), m.getContent(), m.getAttachmentUrl(), m.getCreatedAt(), m.getChat().getId(), m.getSender().getId());
    }

    private User user(Long id) {
        return users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}

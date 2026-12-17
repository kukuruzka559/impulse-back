package org.example.impulseback.mapper;

import org.example.impulseback.dto.response.EventResponse;
import org.example.impulseback.entity.Event;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EventMapper {
    @Mapping(target = "authorId", source = "author.id")
    @Mapping(target = "participantCount", expression = "java(event.getParticipants().size())")
    EventResponse toResponse(Event event);
}

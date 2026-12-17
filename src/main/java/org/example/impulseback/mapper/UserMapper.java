package org.example.impulseback.mapper;

import org.example.impulseback.dto.response.UserResponse;
import org.example.impulseback.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}

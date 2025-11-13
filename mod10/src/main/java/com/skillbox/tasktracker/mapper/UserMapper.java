package com.skillbox.tasktracker.mapper;

import com.skillbox.tasktracker.domain.User;
import com.skillbox.tasktracker.web.dto.UserDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(UserDto dto);
}

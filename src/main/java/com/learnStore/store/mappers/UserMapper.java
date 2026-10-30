package com.learnStore.store.mappers;

import com.learnStore.store.dto.RegisterUserRequest;
import com.learnStore.store.dto.UpdateUserRequest;
import com.learnStore.store.dto.UserDto;
import com.learnStore.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto toDto(User user);
    User toEntity(RegisterUserRequest request);
    void update(UpdateUserRequest request, @MappingTarget User user);
}

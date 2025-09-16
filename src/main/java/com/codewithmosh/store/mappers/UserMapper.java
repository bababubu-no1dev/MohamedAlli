package com.codewithmosh.store.mappers;

import com.codewithmosh.store.dtos.RegisterUserDTO;
import com.codewithmosh.store.dtos.UpdateUserDTO;
import com.codewithmosh.store.dtos.UserDTO;
import com.codewithmosh.store.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDTO toDTO(User user);
    User toEntity(RegisterUserDTO registerUserDTO);
    void update(UpdateUserDTO updateUserDTO, @MappingTarget User user);
}

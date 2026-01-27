package com.example.identityService.mapper;

import com.example.identityService.dto.request.UserCreationRequest;
import com.example.identityService.dto.request.UserUpdateRequest;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.entity.User;
import org.modelmapper.Conditions;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeMap;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    private final ModelMapper modelMapper;

    public UserMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public User toEntity (UserCreationRequest requestDTO){
        return modelMapper.map(requestDTO, User.class);
    }

    public UserResponse toUserResponse(User user){
        return modelMapper.map(user, UserResponse.class);
    }

    public void updateEntity (UserUpdateRequest requestDTO, User user){
         modelMapper.map(requestDTO, user);
    }

    public UserCreationRequest toDTO (User userEntity){
        return modelMapper.map(userEntity, UserCreationRequest.class);
    }
}

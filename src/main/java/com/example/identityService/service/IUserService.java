package com.example.identityService.service;

import com.example.identityService.dto.request.UserCreationRequest;
import com.example.identityService.dto.request.UserUpdateRequest;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.entity.User;

import java.util.List;

public interface IUserService {
    UserResponse createUserRequest(UserCreationRequest request);
    List<User> getListUser();
    User getUserId(String id);
    UserResponse updateUserById(String id, UserUpdateRequest request);
    User deleteUser(String id);
    UserResponse getMyInfor();
}

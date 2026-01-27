package com.example.identityService.service;

import com.example.identityService.dto.request.UpdateUserStatusRequest;
import com.example.identityService.dto.response.UserResponse;

public interface IUserAdminService {
    UserResponse updateUserStatusByUserName(UpdateUserStatusRequest updateUserStatusRequest);
}

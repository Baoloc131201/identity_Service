package com.example.identityService.service.Impl;

import com.example.identityService.Enum.AccountStatus;
import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.UpdateUserStatusRequest;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.entity.User;
import com.example.identityService.exception.AppException;
import com.example.identityService.mapper.UserMapper;
import com.example.identityService.repository.UserRepository;
import com.example.identityService.service.IUserAdminService;
import org.springframework.stereotype.Service;

@Service
public class UserAdminService implements IUserAdminService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserAdminService(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public UserResponse updateUserStatusByUserName(UpdateUserStatusRequest updateUserStatusRequest) {
        User user = userRepository.findByUserName(updateUserStatusRequest.getUserName())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        user.setStatus(AccountStatus.valueOf(updateUserStatusRequest.getStatus()));

        if (updateUserStatusRequest.getStatus().equals("ACTIVE")) {
            user.setFailedLoginAttempts(0);
            user.setLockUntil(null);
        }

        userRepository.save(user);
        return userMapper.toUserResponse(user);
    }
}

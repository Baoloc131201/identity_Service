package com.example.identityService.service.Impl;

import com.example.identityService.Enum.AccountStatus;
import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.Enum.RoleEnum;
import com.example.identityService.dto.request.UserCreationRequest;
import com.example.identityService.dto.request.UserUpdateRequest;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.entity.Role;
import com.example.identityService.entity.User;
import com.example.identityService.exception.AppException;
import com.example.identityService.mapper.UserMapper;
import com.example.identityService.repository.RoleRepository;
import com.example.identityService.repository.UserRepository;
import com.example.identityService.service.IUserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
public class UserService implements IUserService {
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public UserResponse createUserRequest(UserCreationRequest request) {
        if(userRepository.existsByUserName(request.getUserName())){
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        if(userRepository.existsByEmail(request.getEmail())){
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setStatus(AccountStatus.ACTIVE);
        user.setFailedLoginAttempts(0);
        user.setLockUntil(null);

        HashSet<Role> roles = new HashSet<>();
        roleRepository.findById(RoleEnum.ADMIN.name()).ifPresent(roles::add);
        user.setRole(roles);

        try{
            userRepository.save(user);
        }
        catch(DataIntegrityViolationException exception){
            throw new AppException(ErrorCode.USER_EXISTED);
        }

        return userMapper.toUserResponse(user);
    }


    @Override
//    @PostAuthorize("hasRole('ROLE_ADMIN')") get role
    @PostAuthorize("hasAuthority('READ_DATA')") // get permission
    public List<User> getListUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        log.info("UserName: {}", authentication.getName());
        log.info("Role: {}", authentication.getAuthorities());

        if(authentication == null || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken){
            throw new AppException(ErrorCode.TOKEN_INVALID);
        }
        if(userRepository.findAll().isEmpty()){
            throw new AppException(ErrorCode.LIST_EMPTY);
        }
        return userRepository.findAll();
    }

    @Override
    public User getUserId(String id) {
        User user = userRepository.findUserById(id);
        if(Objects.isNull(user)){
            throw new AppException(ErrorCode.USER_NOT_EXISTED);
        }
        return user;
    }

    @Override
    @PostAuthorize("hasRole('ROLE_ADMIN')")
    public UserResponse updateUserById(String id, UserUpdateRequest request) {
        User user = getUserId(id);

        userMapper.updateEntity(request, user);

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        var roles = roleRepository.findAllById(request.getRoles());
        user.setRole(new HashSet<>(roles));

        return userMapper.toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public User deleteUser(String id) {
        User user = getUserId(id);
        userRepository.delete(user);
        return user;
    }

    @Override
    public UserResponse getMyInfor() {
        var context = SecurityContextHolder.getContext();
        String name = context.getAuthentication().getName();

        User user = userRepository.findByUserName(name).orElseThrow(()-> new AppException(ErrorCode.USER_NOT_EXISTED));


        return userMapper.toUserResponse(user);
    }


}

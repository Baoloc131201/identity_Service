package com.example.identityService.controller;

import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.UserCreationRequest;
import com.example.identityService.dto.request.UserUpdateRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.entity.User;
import com.example.identityService.service.Impl.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public APIResponse<UserResponse> createUser(@Valid @RequestBody UserCreationRequest request){
        APIResponse<UserResponse> apiResponse = new APIResponse<>();
        apiResponse.setResult(userService.createUserRequest(request));
        return apiResponse;
    }

    @GetMapping
    public APIResponse<List<User>> getListUser(){
        APIResponse<List<User>> apiResponse = new APIResponse<>();
        apiResponse.setResult(userService.getListUser());
        return apiResponse;
    }

    @GetMapping("/{userId}")
    public User getUserId(@PathVariable("userId") String id){
        return userService.getUserId(id);
    }

    @PutMapping("/{userId}")
    public APIResponse<UserResponse> updateUserId(@PathVariable("userId") String id, @RequestBody UserUpdateRequest request){
        APIResponse<UserResponse> apiResponse = new APIResponse<>();
        apiResponse.setResult(userService.updateUserById(id,request));
        return apiResponse;
    }

    @DeleteMapping("/{userId}")
    public APIResponse<User> deleteUserId(@PathVariable("userId") String id){
        APIResponse<User> apiResponse = new APIResponse<>();
        apiResponse.setResult(userService.deleteUser(id));
        apiResponse.setMessage(ErrorCode.DELETED_USER.getMessage());
        return apiResponse;
    }

    @GetMapping("/myInfor")
    public APIResponse<UserResponse> myInfor(){
        APIResponse<UserResponse> apiResponse = new APIResponse<>();
        apiResponse.setResult(userService.getMyInfor());
        return apiResponse;
    }
}

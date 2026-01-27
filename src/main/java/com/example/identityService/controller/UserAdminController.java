package com.example.identityService.controller;

import com.example.identityService.dto.request.UpdateUserStatusRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.UserResponse;
import com.example.identityService.service.Impl.UserAdminService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/users")
public class UserAdminController {
    private final UserAdminService userAdminService;

    public UserAdminController(UserAdminService userAdminService) {
        this.userAdminService = userAdminService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/status")
    public APIResponse<UserResponse> updateUserStatus(
            @RequestBody UpdateUserStatusRequest request
    ) {
        APIResponse<UserResponse> apiResponse = new APIResponse<>();
        apiResponse.setResult(userAdminService.updateUserStatusByUserName(
                request
        ));
        return apiResponse;
    }
}

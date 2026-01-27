package com.example.identityService.controller;

import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.PermissionRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.PermissionResponse;
import com.example.identityService.entity.Permission;
import com.example.identityService.service.Impl.PermissionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/permission")
@Slf4j
public class PermissionController {

    private final PermissionService permissionService;

    public PermissionController(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    @PostMapping
    APIResponse<PermissionResponse> createPermission(@RequestBody PermissionRequest permissionRequest){
        return APIResponse.<PermissionResponse>builder()
                .result(permissionService.createPermission(permissionRequest))
                .message("create permission successfully")
                .build();
    }

    @GetMapping
    APIResponse<List<PermissionResponse>> getListPermission(){
        return APIResponse.<List<PermissionResponse>>builder()
                .result(permissionService.getAllPermission())
                .build();
    }

    @DeleteMapping("/{permission}")
    APIResponse<Permission> deletePermission(@PathVariable String permission){
        APIResponse<Permission> apiResponse = new APIResponse<>();
        apiResponse.setResult(permissionService.deletedPermission(permission));
        apiResponse.setMessage(ErrorCode.DELETED_PERMISSION.getMessage());
       return apiResponse;
    }
}

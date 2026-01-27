package com.example.identityService.controller;

import com.example.identityService.dto.request.RoleRequest;
import com.example.identityService.dto.response.APIResponse;
import com.example.identityService.dto.response.RoleResponse;
import com.example.identityService.service.Impl.RoleService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/roles")
public class RoleController {
    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    APIResponse<RoleResponse> createRole(@RequestBody RoleRequest request){
        return APIResponse.<RoleResponse>builder()
                .result(roleService.createRole(request))
                .message("create role successfully")
                .build();
    }

    @GetMapping
    APIResponse<List<RoleResponse>> getListRole(){
        return APIResponse.<List<RoleResponse>>builder()
                .result(roleService.getListRole())
                .build();
    }

    @DeleteMapping("/{roleName}")
    APIResponse<RoleResponse> deleteRole(@PathVariable String roleName){
        return APIResponse.<RoleResponse>builder()
                .result(roleService.deleteRole(roleName))
                .message("Deleted role successfully")
                .build();
    }
}

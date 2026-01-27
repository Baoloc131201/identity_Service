package com.example.identityService.service;

import com.example.identityService.dto.request.RoleRequest;
import com.example.identityService.dto.response.RoleResponse;
import com.example.identityService.entity.Role;

import java.util.List;

public interface IRoleService{
    RoleResponse createRole(RoleRequest request);
    List<RoleResponse> getListRole();
    RoleResponse deleteRole(String name);
}

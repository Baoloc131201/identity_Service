package com.example.identityService.mapper;

import com.example.identityService.dto.request.RoleRequest;
import com.example.identityService.dto.response.RoleResponse;
import com.example.identityService.entity.Role;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {
    private final ModelMapper modelMapper;

    public RoleMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public Role toRole(RoleRequest roleRequest){
        return modelMapper.map(roleRequest, Role.class);
    }

    public RoleResponse toRoleResponse(Role role){
        return modelMapper.map(role, RoleResponse.class);
    }
}

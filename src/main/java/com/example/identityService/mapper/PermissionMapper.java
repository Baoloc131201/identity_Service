package com.example.identityService.mapper;

import com.example.identityService.dto.request.PermissionRequest;
import com.example.identityService.dto.response.PermissionResponse;
import com.example.identityService.entity.Permission;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class PermissionMapper {
    private final ModelMapper modelMapper;

    public PermissionMapper(ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    public Permission toPermission(PermissionRequest permissionRequest){
        return modelMapper.map(permissionRequest, Permission.class);
    }

    public PermissionResponse toPermissionResponse(Permission permission){
        return modelMapper.map(permission, PermissionResponse.class);
    }
}

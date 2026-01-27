package com.example.identityService.service.Impl;

import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.PermissionRequest;
import com.example.identityService.dto.response.PermissionResponse;
import com.example.identityService.entity.Permission;
import com.example.identityService.exception.AppException;
import com.example.identityService.mapper.PermissionMapper;
import com.example.identityService.repository.PermissionRepository;
import com.example.identityService.service.IPermissionService;
import com.example.identityService.ultil.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class PermissionService implements IPermissionService {
    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    public PermissionService(PermissionRepository permissionRepository, PermissionMapper permissionMapper) {
        this.permissionRepository = permissionRepository;
        this.permissionMapper = permissionMapper;
    }


    @Override
    public PermissionResponse createPermission(PermissionRequest permissionRequest) {
        if (permissionRequest.getName().isEmpty() || permissionRequest.getDescription().isEmpty()){
            throw new AppException(ErrorCode.OBJECTS_NULL);
        }
        Permission permission = permissionMapper.toPermission(permissionRequest);
        permission.setLocalDate(DateTimeUtil.today().toLocalDate());
        permissionRepository.save(permission);
        return permissionMapper.toPermissionResponse(permission);
    }

    @Override
    public List<PermissionResponse> getAllPermission() {
        var permission = permissionRepository.findAll();
        if(permission.isEmpty()){
            throw new AppException(ErrorCode.LIST_EMPTY);
        }
        return permission.stream().map(permissionMapper::toPermissionResponse).toList();
    }

    @Override
    public Permission deletedPermission(String permission) {
         var permissionObj = permissionRepository.findById(permission);
         if(permissionObj.isEmpty()){
             throw new AppException(ErrorCode.PERMISSION_NOT_EXISTED);
         }
        permissionRepository.delete(permissionObj.get());
        return permissionObj.get();
    }
}

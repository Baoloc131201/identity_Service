package com.example.identityService.service.Impl;

import com.example.identityService.Enum.ErrorCode;
import com.example.identityService.dto.request.RoleRequest;
import com.example.identityService.dto.response.RoleResponse;
import com.example.identityService.entity.Role;
import com.example.identityService.exception.AppException;
import com.example.identityService.mapper.RoleMapper;
import com.example.identityService.repository.PermissionRepository;
import com.example.identityService.repository.RoleRepository;
import com.example.identityService.service.IRoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;

@Service
public class RoleService implements IRoleService {
    private static final Logger log = LoggerFactory.getLogger(RoleService.class);

    private final RoleMapper roleMapper;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    public RoleService(RoleMapper roleMapper, RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleMapper = roleMapper;
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    public RoleResponse createRole(RoleRequest request) {
        if (Objects.isNull(request)){
            throw new AppException(ErrorCode.OBJECTS_NULL);
        }
        if(roleRepository.existsByName(request.getName())){
            throw new AppException(ErrorCode.ROLE_EXISTED);
        }
        Role role = roleMapper.toRole(request);
        var permission = permissionRepository.findAllById(request.getPermissions());

        role.setPermissions(new HashSet<>(permission));
        roleRepository.save(role);
        return roleMapper.toRoleResponse(role);
    }

    @Override
    public List<RoleResponse> getListRole() {
        var roles = roleRepository.findAll();
        if(roles.isEmpty()){
            throw new AppException(ErrorCode.LIST_EMPTY);
        }
        return roles.stream().map(roleMapper::toRoleResponse).toList();
    }

    @Override
    public RoleResponse deleteRole(String name) {
        var role = roleRepository.findById(name);
        if(role.isEmpty()){
            throw new AppException(ErrorCode.ROLE_NOT_EXISTED);
        }
        RoleResponse response = roleMapper.toRoleResponse(role.get());
        roleRepository.delete(role.get());
        return response;
    }
}

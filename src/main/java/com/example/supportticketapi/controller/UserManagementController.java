package com.example.supportticketapi.controller;

import com.example.supportticketapi.dto.request.UpdateUserRoleRequest;
import com.example.supportticketapi.dto.request.UpdateUserStatusRequest;
import com.example.supportticketapi.dto.response.PagedResponse;
import com.example.supportticketapi.dto.response.UserManagementResponse;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.service.UserManagementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('user:read') or hasAuthority('user:manage')")
@Tag(name = "Usuários", description = "Administração de usuários e permissões")
public class UserManagementController {

    private final UserManagementService userManagementService;

    @GetMapping
    @Operation(summary = "Listar usuários")
    public PagedResponse<UserManagementResponse> listUsers(
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "DESC") String direction
    ) {
        return userManagementService.listUsers(role, active, search, page, size, direction);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar usuário por ID")
    public UserManagementResponse getUserById(@PathVariable Long id) {
        return userManagementService.getUserById(id);
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasAuthority('user:manage')")
    @Operation(summary = "Atualizar papel do usuário")
    public UserManagementResponse updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request
    ) {
        return userManagementService.updateRole(id, request);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAuthority('user:manage')")
    @Operation(summary = "Ativar ou desativar usuário")
    public UserManagementResponse updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request
    ) {
        return userManagementService.updateStatus(id, request);
    }
}

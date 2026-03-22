package com.example.supportticketapi.service;

import com.example.supportticketapi.dto.request.UpdateUserRoleRequest;
import com.example.supportticketapi.dto.request.UpdateUserStatusRequest;
import com.example.supportticketapi.dto.response.PagedResponse;
import com.example.supportticketapi.dto.response.UserManagementResponse;
import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.enums.UserRole;
import com.example.supportticketapi.exception.BusinessException;
import com.example.supportticketapi.exception.ResourceNotFoundException;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.specification.UserSpecifications;
import java.util.Comparator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserManagementService {

    private final AppUserRepository appUserRepository;

    @Transactional(readOnly = true)
    public PagedResponse<UserManagementResponse> listUsers(
            UserRole role,
            Boolean active,
            String search,
            int page,
            int size,
            String direction
    ) {
        Sort sort = Sort.by(Sort.Direction.fromOptionalString(direction).orElse(Sort.Direction.DESC), "createdAt");
        Specification<AppUser> specification = Specification.where(UserSpecifications.roleEquals(role))
                .and(UserSpecifications.activeEquals(active))
                .and(UserSpecifications.search(search));

        var pageResult = appUserRepository.findAll(specification, PageRequest.of(page, size, sort));

        return new PagedResponse<>(
                pageResult.getContent().stream()
                        .map(this::toResponse)
                        .toList(),
                pageResult.getNumber(),
                pageResult.getSize(),
                pageResult.getTotalElements(),
                pageResult.getTotalPages(),
                pageResult.isFirst(),
                pageResult.isLast(),
                pageResult.getSort().toString()
        );
    }

    @Transactional(readOnly = true)
    public UserManagementResponse getUserById(Long id) {
        return toResponse(findUserOrThrow(id));
    }

    @Transactional
    public UserManagementResponse updateRole(Long id, UpdateUserRoleRequest request) {
        AppUser user = findUserOrThrow(id);
        if (user.getRole() == request.role()) {
            throw new BusinessException("O usuário já possui o papel informado.");
        }

        user.setRole(request.role());
        return toResponse(appUserRepository.save(user));
    }

    @Transactional
    public UserManagementResponse updateStatus(Long id, UpdateUserStatusRequest request) {
        AppUser user = findUserOrThrow(id);
        if (user.isActive() == request.active()) {
            throw new BusinessException("O usuário já possui o status informado.");
        }

        user.setActive(request.active());
        return toResponse(appUserRepository.save(user));
    }

    private AppUser findUserOrThrow(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário com ID " + id + " não encontrado."));
    }

    private UserManagementResponse toResponse(AppUser user) {
        return new UserManagementResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.isActive(),
                user.getLastLoginAt(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getRole().permissions().stream().sorted(Comparator.comparing(Enum::name)).toList()
        );
    }
}

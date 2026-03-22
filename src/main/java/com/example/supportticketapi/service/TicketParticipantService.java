package com.example.supportticketapi.service;

import com.example.supportticketapi.entity.AppUser;
import com.example.supportticketapi.exception.BusinessException;
import com.example.supportticketapi.exception.ResourceNotFoundException;
import com.example.supportticketapi.repository.AppUserRepository;
import com.example.supportticketapi.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class TicketParticipantService {

    private final AppUserRepository appUserRepository;

    public AppUser resolveRequester(String requesterEmail, String requesterName, AuthenticatedUser currentUser) {
        if (!currentUser.isTechnician()) {
            return findUserByIdOrThrow(currentUser.getId());
        }

        return appUserRepository.findByEmailIgnoreCase(requesterEmail.trim())
                .map(user -> validateRequesterIdentity(user, requesterName))
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Solicitante com e-mail " + requesterEmail.trim() + " não encontrado."
                ));
    }

    public AppUser resolveAssignee(String assigneeEmail) {
        if (!StringUtils.hasText(assigneeEmail)) {
            return null;
        }
        return findUserByEmailOrThrow(assigneeEmail);
    }

    public AppUser findUserByEmailOrThrow(String email) {
        return appUserRepository.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new ResourceNotFoundException("Usuário com e-mail " + email + " não encontrado."));
    }

    private AppUser findUserByIdOrThrow(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário autenticado não encontrado."));
    }

    private AppUser validateRequesterIdentity(AppUser user, String requesterName) {
        if (!user.getFullName().equalsIgnoreCase(requesterName.trim())) {
            throw new BusinessException("O nome informado não corresponde ao solicitante cadastrado.");
        }
        return user;
    }
}

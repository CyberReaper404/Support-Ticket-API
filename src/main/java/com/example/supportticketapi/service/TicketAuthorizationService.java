package com.example.supportticketapi.service;

import com.example.supportticketapi.entity.Ticket;
import com.example.supportticketapi.exception.ForbiddenOperationException;
import com.example.supportticketapi.security.AuthenticatedUser;
import org.springframework.stereotype.Service;

@Service
public class TicketAuthorizationService {

    public void assertCanAccess(AuthenticatedUser user, Ticket ticket) {
        if (user.isTechnician()) {
            return;
        }

        if (!ticket.getRequester().getId().equals(user.getId())) {
            throw new ForbiddenOperationException("Você não possui acesso a este chamado.");
        }
    }

    public void assertTechnician(AuthenticatedUser user) {
        if (!user.isTechnician()) {
            throw new ForbiddenOperationException("Esta operação exige perfil TECHNICIAN.");
        }
    }
}

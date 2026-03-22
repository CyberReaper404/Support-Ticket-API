package com.example.supportticketapi.repository;

import com.example.supportticketapi.entity.TicketAttachment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketAttachmentRepository extends JpaRepository<TicketAttachment, Long> {

    Optional<TicketAttachment> findByIdAndTicketId(Long id, Long ticketId);
}

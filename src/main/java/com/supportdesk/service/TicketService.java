package com.supportdesk.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.supportdesk.dto.ReplyDTO;
import com.supportdesk.dto.TicketDTO;
import com.supportdesk.dto.UserDTO;
import com.supportdesk.model.Reply;
import com.supportdesk.model.Ticket;
import com.supportdesk.model.User;
import com.supportdesk.repository.TicketRepository;
import com.supportdesk.repository.UserRepository;




@Service
public class TicketService {

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    // ✅ Create Ticket
    public Ticket createTicket(Ticket ticket, Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ticket.setUser(user);
        ticket.setCreatedAt(LocalDateTime.now());
        ticket.setStatus("OPEN");

        return ticketRepository.save(ticket);
    }

    

    // ✅ Update Status
    public Ticket updateStatus(int ticketId, String status) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        ticket.setStatus(status);

        return ticketRepository.save(ticket);
    }

    // ✅ Assign Ticket
    public Ticket assignTicket(int ticketId, Long userId) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        ticket.setAssignedTo(user);

        return ticketRepository.save(ticket);
    }
// ✅ Get tickets assigned to a support/admin
public List<Ticket> getTicketsAssignedTo(Long userId) {
    return ticketRepository.findByAssignedTo_Id(userId);
}
// ✅ Get tickets created by a user
public List<Ticket> getTicketsByUser(Long userId) {
    return ticketRepository.findByUser_Id(userId);
}
public Page<Ticket> getTicketsPaginated(int page, int size) {
    return ticketRepository.findAll(PageRequest.of(page, size));
}
public Page<Ticket> getTicketsPaginated(int page, int size, String sortBy, String direction) {

    Sort sort = direction.equalsIgnoreCase("desc")
            ? Sort.by(sortBy).descending()
            : Sort.by(sortBy).ascending();

    Pageable pageable = PageRequest.of(page, size, sort);

    return ticketRepository.findAll(pageable);
}
public Page<TicketDTO> getAllTickets(Pageable pageable) {
    return ticketRepository.findAll(pageable)
            .map(this::convertToDTO);
}

public Page<TicketDTO> getTicketsByPriority(String priority, Pageable pageable) {
    return ticketRepository.findByPriority(priority, pageable)
            .map(this::convertToDTO);
}

public Page<TicketDTO> getTicketsByStatus(String status, Pageable pageable) {
    return ticketRepository.findByStatus(status, pageable)
            .map(this::convertToDTO);
}

public Page<TicketDTO> getTicketsByStatusAndPriority(String status, String priority, Pageable pageable) {
    return ticketRepository.findByStatusAndPriority(status, priority, pageable)
            .map(this::convertToDTO);
}

// ✅ Get all tickets (simple list)
public List<Ticket> getAllTickets() {
    return ticketRepository.findAll();
}
private TicketDTO convertToDTO(Ticket ticket) {
    TicketDTO dto = new TicketDTO();

    dto.setId(ticket.getId());
    dto.setTitle(ticket.getTitle());
    dto.setDescription(ticket.getDescription());
    dto.setStatus(ticket.getStatus());
    dto.setPriority(ticket.getPriority());
    dto.setCreatedAt(ticket.getCreatedAt());

    dto.setUserId(ticket.getUser().getId());
    dto.setUserName(ticket.getUser().getName());

    if (ticket.getAssignedTo() != null) {
        dto.setAssignedToId(ticket.getAssignedTo().getId());
        dto.setAssignedToName(ticket.getAssignedTo().getName());
    }

    // ✅ Replies mapping
    if (ticket.getReplies() != null) {
        List<ReplyDTO> replyDTOs = ticket.getReplies()
                .stream()
                .map(this::convertReplyToDTO)
                .toList();
        dto.setReplies(replyDTOs);
    }

    return dto;
}

private ReplyDTO convertReplyToDTO(Reply reply) {
    return new ReplyDTO(
            reply.getId(),
            reply.getMessage(),
            reply.getCreatedAt(),
            new UserDTO(
                    reply.getSender().getId(),
                    reply.getSender().getName(),
                    reply.getSender().getEmail(),
                    reply.getSender().getRole()
            )
    );
}


}

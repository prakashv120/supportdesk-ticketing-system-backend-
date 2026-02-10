package com.supportdesk.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.supportdesk.model.Reply;
import com.supportdesk.model.Ticket;
import com.supportdesk.model.User;
import com.supportdesk.repository.ReplyRepository;
import com.supportdesk.repository.TicketRepository;
import com.supportdesk.repository.UserRepository;

@Service
public class ReplyService {

    @Autowired
    private ReplyRepository replyRepository;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private UserRepository userRepository;

    // ✅ ADD REPLY TO TICKET
    public Reply addReply(int ticketId, Reply reply) {

        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        // ❌ Cannot reply if CLOSED
        if ("CLOSED".equalsIgnoreCase(ticket.getStatus())) {
            throw new RuntimeException("Cannot reply. Ticket is CLOSED");
        }

        // ✅ Fetch full user
        User sender = userRepository.findById(reply.getSender().getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        reply.setSender(sender);
        reply.setTicket(ticket);
        reply.setCreatedAt(LocalDateTime.now());

        // ⭐ SMART STATUS LOGIC
        if ("USER".equalsIgnoreCase(sender.getRole())) {
            ticket.setStatus("IN_PROGRESS");
        }

        if ("SUPPORT".equalsIgnoreCase(sender.getRole())) {
            ticket.setStatus("CLOSED");
        }

        ticketRepository.save(ticket);

        return replyRepository.save(reply);
    }

    // ✅ GET REPLIES BY TICKET
    public List<Reply> getRepliesByTicket(int ticketId) {
        return replyRepository.findByTicketId(ticketId);
    }
}

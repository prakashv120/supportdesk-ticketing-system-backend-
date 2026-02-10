package com.supportdesk.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.supportdesk.dto.TicketDTO;
import com.supportdesk.model.Ticket;
import com.supportdesk.service.TicketService;


@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    @Autowired
    private TicketService ticketService;

    // ✅ Create Ticket
    @PostMapping("/{userId}")
    public Ticket createTicket(@RequestBody Ticket ticket,
                               @PathVariable Long userId) {
        return ticketService.createTicket(ticket, userId);
    }

    // ✅ Get All Tickets
    @GetMapping
    public List<Ticket> getAllTickets() {
        return ticketService.getAllTickets();
    }

    // ✅ Update Ticket Status
    @PutMapping("/status/{id}")
    public Ticket updateTicketStatus(@PathVariable int id,
                                     @RequestParam String status) {
        return ticketService.updateStatus(id, status);
    }

    // ✅ Assign Ticket
    @PutMapping("/assign/{ticketId}/{userId}")
    public Ticket assignTicket(@PathVariable int ticketId,
                               @PathVariable Long userId) {
        return ticketService.assignTicket(ticketId, userId);
    }

    // ✅ Tickets assigned to support/admin
    @GetMapping("/assigned/{userId}")
    public List<Ticket> getAssignedTickets(@PathVariable Long userId) {
        return ticketService.getTicketsAssignedTo(userId);
    }

    // ✅ Tickets created by user
    @GetMapping("/user/{userId}")
    public List<Ticket> getTicketsByUser(@PathVariable Long userId) {
        return ticketService.getTicketsByUser(userId);
    }

    // ✅ Pagination + Sorting + Filters
    // GET /api/tickets/page?page=0&size=5&status=OPEN&priority=HIGH&sortBy=createdAt&direction=desc
    @GetMapping("/page")
    public Page<TicketDTO> getTicketsPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc") ?
                Sort.by(sortBy).ascending() :
                Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        if (status == null && priority == null) {
            return ticketService.getAllTickets(pageable);
        }

        if (status != null && priority == null) {
            return ticketService.getTicketsByStatus(status, pageable);
        }

        if (status == null && priority != null) {
            return ticketService.getTicketsByPriority(priority, pageable);
        }

        return ticketService.getTicketsByStatusAndPriority(status, priority, pageable);
    }
}

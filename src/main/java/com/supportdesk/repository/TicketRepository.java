package com.supportdesk.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.supportdesk.model.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Integer> {

    // For simple list APIs
    java.util.List<Ticket> findByAssignedTo_Id(Long userId);
    java.util.List<Ticket> findByUser_Id(Long userId);

    // For pagination + filters
    Page<Ticket> findByStatus(String status, Pageable pageable);
    Page<Ticket> findByPriority(String priority, Pageable pageable);
    Page<Ticket> findByStatusAndPriority(String status, String priority, Pageable pageable);
}

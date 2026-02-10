package com.supportdesk.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.supportdesk.dto.ReplyDTO;
import com.supportdesk.dto.UserDTO;
import com.supportdesk.model.Reply;
import com.supportdesk.service.ReplyService;

@RestController
@RequestMapping("/api")
public class ReplyController {

    @Autowired
    private ReplyService replyService;

    // ✅ ADD REPLY TO A TICKET
    @PostMapping("/tickets/{ticketId}/replies")
    public ReplyDTO addReply(
            @PathVariable int ticketId,
            @RequestBody Reply reply) {

        Reply savedReply = replyService.addReply(ticketId, reply);

        return new ReplyDTO(
                savedReply.getId(),
                savedReply.getMessage(),
                savedReply.getCreatedAt(),
                new UserDTO(
                        savedReply.getSender().getId(),
                        savedReply.getSender().getName(),
                        savedReply.getSender().getEmail(),
                        savedReply.getSender().getRole()
                )
        );
    }

    // ✅ GET REPLIES OF A TICKET
    @GetMapping("/tickets/{ticketId}/replies")
    public List<ReplyDTO> getReplies(@PathVariable int ticketId) {
        return replyService.getRepliesByTicket(ticketId)
                .stream()
                .map(reply -> new ReplyDTO(
                        reply.getId(),
                        reply.getMessage(),
                        reply.getCreatedAt(),
                        new UserDTO(
                                reply.getSender().getId(),
                                reply.getSender().getName(),
                                reply.getSender().getEmail(),
                                reply.getSender().getRole()
                        )
                ))
                .collect(Collectors.toList());
    }
}

package com.supportdesk.dto;

import java.time.LocalDateTime;

public class ReplyDTO {

    private int id;
    private String message;
    private LocalDateTime createdAt;
    private UserDTO sender;

    public ReplyDTO() {
    }

    public ReplyDTO(int id, String message, LocalDateTime createdAt, UserDTO sender) {
        this.id = id;
        this.message = message;
        this.createdAt = createdAt;
        this.sender = sender;
    }

    public int getId() { return id; }
    public String getMessage() { return message; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public UserDTO getSender() { return sender; }

    public void setId(int id) { this.id = id; }
    public void setMessage(String message) { this.message = message; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setSender(UserDTO sender) { this.sender = sender; }
}

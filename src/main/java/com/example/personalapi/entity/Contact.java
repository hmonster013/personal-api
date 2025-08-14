package com.example.personalapi.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "contacts")
@Getter
@Setter
public class Contact extends BaseEntity {

    public enum Status {
        NEW, READ, REPLIED, CLOSED
    }

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "email", nullable = false)
    private String email;

    @Column(name = "subject", length = 500, nullable = false)
    private String subject;

    @Lob
    @Column(name = "message", nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status = Status.NEW;

    @Column(name = "ip_address")
    private String ipAddress;

    @Lob
    @Column(name = "user_agent")
    private String userAgent;

    @Lob
    @Column(name = "admin_notes")
    private String adminNotes;

    @Column(name = "replied_at")
    private LocalDateTime repliedAt;
}

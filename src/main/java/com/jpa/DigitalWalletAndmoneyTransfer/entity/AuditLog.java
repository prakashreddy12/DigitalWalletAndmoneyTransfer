package com.jpa.DigitalWalletAndmoneyTransfer.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_logs")
public class AuditLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String action;
    private Instant occurredAt = Instant.now();

    public AuditLog() {}
    public AuditLog(String action) { this.action = action; }
    public Long getId() { return id; }
    public String getAction() { return action; }
}

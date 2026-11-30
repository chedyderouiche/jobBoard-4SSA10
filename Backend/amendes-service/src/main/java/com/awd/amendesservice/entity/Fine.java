package com.awd.amendesservice.entity;

import com.awd.amendesservice.enums.FineStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "fines")
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Double amount;

    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FineStatus status;

    private LocalDateTime createdAt;

    // Une amende peut avoir plusieurs paiements
    @OneToMany(mappedBy = "fine", cascade = CascadeType.ALL)
    private List<Payment> payments;

    // Constructeur vide (obligatoire pour JPA)
    public Fine() {}

    // --- GETTERS ET SETTERS ---
    // (Astuce IntelliJ : fais Alt+Insert -> Getter and Setter -> Sélectionne tout -> OK)
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public FineStatus getStatus() { return status; }
    public void setStatus(FineStatus status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public List<Payment> getPayments() { return payments; }
    public void setPayments(List<Payment> payments) { this.payments = payments; }
}
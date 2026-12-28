package com.awd.amendesservice.entity;

import com.awd.amendesservice.enums.FineStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "fines")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Fine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    private Long bondId; // Référence à l'emprunt (UML)

    @Column(nullable = false)
    private Double amount;

    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FineStatus status;

    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "fine", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Payment> payments;

    public Fine() {}

    // Méthode métier UML : calcule et ajoute la pénalité de retard
    public Double calculateLateFee(int daysOverdue) {
        if (daysOverdue <= 0) return 0.0;
        double lateFee = daysOverdue * 5.0; // Exemple : 5 DT par jour de retard
        this.amount += lateFee;
        return lateFee;
    }

    // Méthode métier UML
    public void markAsPaid() {
        this.status = FineStatus.PAID;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getBondId() { return bondId; }
    public void setBondId(Long bondId) { this.bondId = bondId; }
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
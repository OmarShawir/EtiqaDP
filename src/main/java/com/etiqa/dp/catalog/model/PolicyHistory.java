package com.etiqa.dp.catalog.model;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Append-only history of purchases and renewals (shown on PG-23). */
@Entity
@Table(name = "policy_history")
public class PolicyHistory {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private PolicyEvent event;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "event_date", nullable = false)
    private LocalDateTime eventDate;

    /** Wallet reference that paid for it (e.g. RNW-3), or a seed reference. */
    @Column(length = 60)
    private String reference;

    protected PolicyHistory() {}

    public PolicyHistory(Policy policy, PolicyEvent event, BigDecimal amount, LocalDateTime eventDate, String reference) {
        this.policy = policy; this.event = event; this.amount = amount; this.eventDate = eventDate; this.reference = reference;
    }

    public Long getId() { return id; }
    public Policy getPolicy() { return policy; }
    public PolicyEvent getEvent() { return event; }
    public BigDecimal getAmount() { return amount; }
    public LocalDateTime getEventDate() { return eventDate; }
    public String getReference() { return reference; }
}

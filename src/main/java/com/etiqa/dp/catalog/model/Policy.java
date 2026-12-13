package com.etiqa.dp.catalog.model;

import com.etiqa.dp.user.model.User;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/** A customer's policy. Initial policies come from seed data; M7 renews and creates them. */
@Entity
@Table(name = "policy")
public class Policy {

    /** A policy whose renewal date is within this many days shows the DUE_SOON badge (decision #7). */
    public static final int DUE_SOON_DAYS = 30;

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "policy_number", nullable = false, unique = true, length = 30)
    private String policyNumber;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private User customer;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Enumerated(EnumType.STRING) @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private PolicyStatus status = PolicyStatus.ACTIVE;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "renewal_date", nullable = false)
    private LocalDate renewalDate;

    /** Premium agreed for this policy (kept even if the product's premium changes later). */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal premium;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Policy() {}

    public Policy(String policyNumber, User customer, Product product, LocalDate startDate,
                  LocalDate renewalDate, BigDecimal premium) {
        this.policyNumber = policyNumber; this.customer = customer; this.product = product;
        this.startDate = startDate; this.renewalDate = renewalDate; this.premium = premium;
    }

    @PrePersist void onCreate() { createdAt = LocalDateTime.now(); }

    /** ACTIVE, DUE_SOON or EXPIRED, for the status badge. */
    public String getDisplayStatus() {
        if (status == PolicyStatus.EXPIRED) return "EXPIRED";
        return getDaysUntilRenewal() <= DUE_SOON_DAYS ? "DUE_SOON" : "ACTIVE";
    }

    public long getDaysUntilRenewal() {
        return ChronoUnit.DAYS.between(LocalDate.now(), renewalDate);
    }

    public Long getId() { return id; }
    public String getPolicyNumber() { return policyNumber; }
    public User getCustomer() { return customer; }
    public Product getProduct() { return product; }
    public PolicyStatus getStatus() { return status; }
    public void setStatus(PolicyStatus status) { this.status = status; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getRenewalDate() { return renewalDate; }
    public void setRenewalDate(LocalDate renewalDate) { this.renewalDate = renewalDate; }
    public BigDecimal getPremium() { return premium; }
    public void setPremium(BigDecimal premium) { this.premium = premium; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}

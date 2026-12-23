package org.ikigaidigital.withdrawal.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "withdrawals")
public class Withdrawal {
    @Id
    private int id;
    private int timeDepositId;
    private BigDecimal amount;
    private LocalDate date;

    protected Withdrawal() {
    }

    public Withdrawal(int id, int timeDepositId, BigDecimal amount, LocalDate date) {
        this.id = id;
        this.timeDepositId = timeDepositId;
        this.amount = amount;
        this.date = date;
    }

    public int getId() {
        return id;
    }

    public int getTimeDepositId() {
        return timeDepositId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }
}

package org.ikigaidigital.timedeposit.model;

import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.ikigaidigital.timedeposit.util.BalanceConverter;

import java.time.LocalDate;

@Entity
@Table(name = "timeDeposits")
public class TimeDeposit {
    @Id
    private int id;
    private String planType;
    @Convert(converter = BalanceConverter.class)
    private Double balance;
    private LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;

    protected TimeDeposit() {
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate) {
        this(id, planType, balance, openedDate, null);
    }

    public TimeDeposit(int id, String planType, Double balance, LocalDate openedDate,
                       LocalDate lastInterestAppliedDate) {
        this.id = id;
        this.planType = planType;
        this.balance = balance;
        this.openedDate = openedDate;
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }

    public int getId() { return id; }

    public String getPlanType() {
        return planType;
    }

    public Double getBalance() {
        return balance;
    }

    public LocalDate getOpenedDate() {
        return openedDate;
    }

    public LocalDate getLastInterestAppliedDate() {
        return lastInterestAppliedDate;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }

    public void setLastInterestAppliedDate(LocalDate lastInterestAppliedDate) {
        this.lastInterestAppliedDate = lastInterestAppliedDate;
    }
}

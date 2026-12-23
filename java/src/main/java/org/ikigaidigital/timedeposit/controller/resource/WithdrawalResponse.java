package org.ikigaidigital.timedeposit.controller.resource;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WithdrawalResponse(int id, BigDecimal amount, LocalDate date) {
}

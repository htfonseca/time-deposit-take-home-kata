package org.ikigaidigital.timedeposit.util;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Stores balances as decimals in whole cents, while the calculator keeps working with doubles.
 */
@Converter
public class BalanceConverter implements AttributeConverter<Double, BigDecimal> {
    private static final int MONEY_SCALE = 2;

    @Override
    public BigDecimal convertToDatabaseColumn(Double balance) {
        return balance == null ? null : BigDecimal.valueOf(balance).setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }

    @Override
    public Double convertToEntityAttribute(BigDecimal balance) {
        return balance == null ? null : balance.doubleValue();
    }
}

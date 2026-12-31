package com.teresol.dataaccess.ms.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

final class LoanFinancialCalculator {

    private LoanFinancialCalculator() {
    }

    static Values calculate(
            LocalDate grantDate, BigDecimal dealAmount, BigDecimal applicableRate, int noOfDays) {
        BigDecimal profitAmount = calculateAccrualMarkup(dealAmount, applicableRate, noOfDays);
        BigDecimal receivableAmount = dealAmount
                .add(profitAmount)
                .setScale(2, RoundingMode.HALF_UP);
        return new Values(grantDate.plusDays(noOfDays), profitAmount, receivableAmount);
    }

    static BigDecimal calculateAccrualMarkup(
            BigDecimal dealAmount, BigDecimal applicableRate, long noOfDays) {
        return dealAmount
                .multiply(applicableRate)
                .multiply(BigDecimal.valueOf(noOfDays))
                .divide(BigDecimal.valueOf(36500), 2, RoundingMode.HALF_UP);
    }

    record Values(LocalDate maturityDate, BigDecimal profitAmount, BigDecimal receivableAmount) {
    }
}

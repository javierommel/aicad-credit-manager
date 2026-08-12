package com.aicad.api.domain.service;

import com.aicad.api.domain.model.credit.Installment;
import com.aicad.api.domain.model.credit.value.InterestRate;
import com.aicad.api.domain.model.credit.value.Money;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class AmortizationCalculator {

    private static final int CALCULATION_SCALE = 10;
    private static final int MONEY_SCALE = 2;
    private static final MathContext MATH_CONTEXT = new MathContext(CALCULATION_SCALE, RoundingMode.HALF_UP);
    private static final RoundingMode MONEY_ROUNDING = RoundingMode.HALF_UP;

    private AmortizationCalculator() {
    }

    public static List<Installment> calculate(
            Money principal,
            InterestRate annualInterestRate,
            int termMonths,
            LocalDate firstDueDate
    ) {
        if (termMonths < 1) {
            throw new IllegalArgumentException("Term must be at least 1 month");
        }

        String currency = principal.currency();
        BigDecimal principalAmount = principal.amount();
        BigDecimal monthlyRate = annualInterestRate.monthlyRate();
        BigDecimal fixedPayment = calculateFixedPayment(principalAmount, monthlyRate, termMonths);

        List<Installment> installments = new ArrayList<>(termMonths);
        BigDecimal allocatedPrincipal = BigDecimal.ZERO.setScale(MONEY_SCALE, MONEY_ROUNDING);
        BigDecimal remainingBalance = principalAmount;

        for (int month = 1; month <= termMonths; month++) {
            BigDecimal interestAmount = roundMoney(monthlyRate.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO
                    : remainingBalance.multiply(monthlyRate, MATH_CONTEXT));

            BigDecimal principalAmountForMonth;
            BigDecimal totalAmount;

            if (month == termMonths) {
                principalAmountForMonth = principalAmount.subtract(allocatedPrincipal);
                totalAmount = principalAmountForMonth.add(interestAmount);
            } else {
                totalAmount = roundMoney(fixedPayment);
                principalAmountForMonth = totalAmount.subtract(interestAmount);
                allocatedPrincipal = allocatedPrincipal.add(principalAmountForMonth);
                remainingBalance = principalAmount.subtract(allocatedPrincipal, MATH_CONTEXT);
            }

            installments.add(Installment.scheduled(
                    month,
                    firstDueDate.plusMonths(month - 1L),
                    toMoney(principalAmountForMonth, currency),
                    toMoney(interestAmount, currency),
                    toMoney(totalAmount, currency)
            ));
        }

        return installments;
    }

    private static BigDecimal calculateFixedPayment(BigDecimal principal, BigDecimal monthlyRate, int termMonths) {
        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(termMonths), CALCULATION_SCALE, RoundingMode.HALF_UP);
        }

        BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyRate, MATH_CONTEXT);
        BigDecimal factor = onePlusRate.pow(termMonths, MATH_CONTEXT);
        BigDecimal numerator = principal.multiply(monthlyRate, MATH_CONTEXT).multiply(factor, MATH_CONTEXT);
        BigDecimal denominator = factor.subtract(BigDecimal.ONE, MATH_CONTEXT);
        return numerator.divide(denominator, CALCULATION_SCALE, RoundingMode.HALF_UP);
    }

    private static BigDecimal roundMoney(BigDecimal amount) {
        return amount.setScale(MONEY_SCALE, MONEY_ROUNDING);
    }

    private static Money toMoney(BigDecimal amount, String currency) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Money.zero(currency);
        }
        return Money.ofPositive(amount, currency);
    }
}

package com.example.SpringInitial.service;

import com.example.SpringInitial.enums.EmploymentStatus;
import com.example.SpringInitial.enums.Gender;
import com.example.SpringInitial.enums.MaritalStatus;
import com.example.SpringInitial.dto.CreditDTO;
import com.example.SpringInitial.dto.EmploymentDTO;
import com.example.SpringInitial.dto.PaymentScheduleElement;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CreditService {

    @Value("${loan.baseRate:20}")
    private BigDecimal baseRateAnnualPct;

    public CreditDTO calculateCredit(
            BigDecimal amount,
            int termMonths,
            Gender gender,
            LocalDate birthdate,
            MaritalStatus maritalStatus,
            EmploymentDTO employment
    ) {
        CreditDTO credit = new CreditDTO();
        BigDecimal salary = employment.getSalary();
        BigDecimal maxBySalary = salary.divide(BigDecimal.valueOf(20), 2, RoundingMode.HALF_UP);
        int age = Period.between(birthdate, LocalDate.now()).getYears();

        if (employment.getEmploymentStatus() == EmploymentStatus.Безработный
                || amount.compareTo(maxBySalary) > 0
                || age < 20 || age > 60
                || employment.getWorkExperienceTotal() < 12) {
            credit.setInsuranceEnabled(false);
            credit.setSalaryClient(false);
            return credit;
        }

        BigDecimal rate = baseRateAnnualPct;
        switch (employment.getEmploymentStatus()) {
            case Самозанятый -> {
                rate = rate.add(BigDecimal.ONE);
                credit.setInsuranceEnabled(true);
            }
            default -> {
                rate = rate.add(BigDecimal.valueOf(3));
                credit.setInsuranceEnabled(true);
            }
        }

        String position = employment.getPosition().toString();
        if (position.equals("Менеджер среднего звена")) {
            rate = rate.subtract(BigDecimal.valueOf(2));
        } else {
            rate = rate.subtract(BigDecimal.valueOf(4));
        }

        if (maritalStatus == MaritalStatus.Замужем || maritalStatus == MaritalStatus.Женат) {
            rate = rate.subtract(BigDecimal.valueOf(3));
        } else {
            rate = rate.add(BigDecimal.ONE);
            credit.setInsuranceEnabled(true);
        }

        if (gender == Gender.Женщина && age >= 35 && age <= 60) {
            credit.setSalaryClient(true);
            rate = rate.subtract(BigDecimal.valueOf(3));
        } else if (gender == Gender.Мужчина && age >= 30 && age <= 55) {
            rate = rate.subtract(BigDecimal.valueOf(3));
        } else {
            rate = rate.add(BigDecimal.valueOf(3));
            credit.setInsuranceEnabled(true);
        }

        BigDecimal monthlyRate = rate.divide(BigDecimal.valueOf(12 * 100), 10, RoundingMode.HALF_UP);
        BigDecimal numerator = monthlyRate.multiply((BigDecimal.ONE.add(monthlyRate)).pow(termMonths));
        BigDecimal denominator = (BigDecimal.ONE.add(monthlyRate)).pow(termMonths).subtract(BigDecimal.ONE);
        BigDecimal payment = amount.multiply(numerator.divide(denominator, 2, RoundingMode.HALF_UP));
        BigDecimal totalAmount = payment.multiply(BigDecimal.valueOf(termMonths));

        credit.setAmount(amount);
        credit.setTerm(termMonths);
        credit.setMonthlyPayment(payment);
        credit.setRate(rate);
        credit.setPsk(totalAmount);
        credit.setPaymentSchedule(calculateSchedule(termMonths, rate, amount, LocalDate.now(), payment));

        return credit;
    }

    public List<PaymentScheduleElement> calculateSchedule(int months, BigDecimal rate, BigDecimal amount, LocalDate startDate, BigDecimal payment) {

        List<PaymentScheduleElement> schedule = new ArrayList<>();
        BigDecimal monthlyRate = rate.divide(BigDecimal.valueOf(12 * 100), 10, RoundingMode.HALF_UP);
        BigDecimal remaining = amount;

        for (int i = 1; i <= months; i++) {
            BigDecimal interest = remaining.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal debt = payment.subtract(interest).setScale(2, RoundingMode.HALF_UP);
            remaining = remaining.subtract(debt).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            PaymentScheduleElement element = new PaymentScheduleElement();
            element.setNumber(i);
            element.setDate(startDate.plusMonths(i));
            element.setTotalPayment(payment);
            element.setInterestPayment(interest);
            element.setDebtPayment(debt);
            element.setRemainingDebt(remaining);

            schedule.add(element);
        }

        return schedule;
    }
}

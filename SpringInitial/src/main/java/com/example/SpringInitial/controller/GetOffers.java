package com.example.SpringInitial.controller;

import com.example.SpringInitial.dto.CreditDTO;
import com.example.SpringInitial.dto.LoanApplicationRequestDTO;
import com.example.SpringInitial.dto.LoanOfferDTO;
import com.example.SpringInitial.dto.ScoringDataDTO;
import com.example.SpringInitial.service.OfficeService;
import com.example.SpringInitial.service.CreditService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class GetOffers {

    private final OfficeService officeService;
    private final CreditService creditDTOService;

    @PostMapping("/conveyor/offers")
    public List<LoanOfferDTO> getOffer(@RequestBody LoanApplicationRequestDTO request) {
        return officeService.getOffer(
                request.getAmount(),
                request.getTerm(),
                request.getFirstName(),
                request.getLastName(),
                request.getMiddleName(),
                request.getEmail(),
                request.getBirthdate(),
                request.getPassportNumber(),
                request.getPassportSeries()
        );
    }
        @PostMapping("/conveyor/calculation")
        private CreditDTO creditDTO(@RequestBody ScoringDataDTO scoring){
            return creditService.creditDTO(
                    scoring.getAmount(),
                    scoring.getTerm(),
                    scoring.getFirstName(),
                    scoring.getLastName(),
                    scoring.getMiddleName(),
                    scoring.getGender(),
                    scoring.getBirthdate(),
                    scoring.getPassportNumber(),
                    scoring.getPassportSeries(),
                    scoring.getPassportIssueDate(),
                    scoring.getPassportIssueBranch(),
                    scoring.getMaritalStatus(),
                    scoring.getDependentAmount(),
                    scoring.getEmployment(),
                    scoring.getAccount(),
                    scoring.isInsuranceEnabled(),
                    scoring.isSalaryClient()
            );
        }
    }


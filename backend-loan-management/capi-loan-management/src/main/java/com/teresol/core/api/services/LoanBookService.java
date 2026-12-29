package com.teresol.core.api.services;

import java.util.List;

import com.teresol.core.api.dto.AccountTitleResponseDTO;
import com.teresol.core.api.dto.BaseRateResponseDTO;
import com.teresol.core.api.dto.BookLoanRequestDTO;
import com.teresol.core.api.dto.BookLoanResponseDTO;
import com.teresol.core.api.dto.LimitsInfoResponseDTO;
import com.teresol.core.api.dto.LoanBookRequestDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanBookService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    public List<AccountTitleResponseDTO> getAccountTitle(LoanBookRequestDTO request) {
        try {
            return dataAccessClient.getAccountTitle(request);
        } catch (Exception e) {
            logger.error("Unable to retrieve account title from data access", e);
            return List.of(AccountTitleResponseDTO.error("Unable to fetch data"));
        }
    }

    public List<LimitsInfoResponseDTO> getLimitsInfo(LoanBookRequestDTO request) {
        try {
            return dataAccessClient.getLimitsInfo(request);
        } catch (Exception e) {
            logger.error("Unable to retrieve account limits from data access", e);
            return List.of(LimitsInfoResponseDTO.error("Unable to fetch data"));
        }
    }

    public List<BaseRateResponseDTO> getAllBaseRate() {
        try {
            return dataAccessClient.getAllBaseRate();
        } catch (Exception e) {
            logger.error("Unable to retrieve base rates from data access", e);
            return List.of(BaseRateResponseDTO.error("Unable to fetch base rates"));
        }
    }

    public List<BookLoanResponseDTO> bookLoan(BookLoanRequestDTO request) {
        try {
            return dataAccessClient.bookLoan(request);
        } catch (Exception e) {
            logger.error("Unable to book loan through data access", e);
            return List.of(BookLoanResponseDTO.error("Unable to book loan"));
        }
    }
}

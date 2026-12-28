package com.teresol.core.api.services;

import com.teresol.core.api.dto.LoanCancelGetRequestDTO;
import com.teresol.core.api.dto.LoanCancelGetResponseDTO;
import com.teresol.core.api.dto.LoanCancelPostRequestDTO;
import com.teresol.core.api.dto.LoanCancelPostResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanCancelService {

    @Inject
    Logger logger;

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    public List<LoanCancelGetResponseDTO> getLoanCancelInfo(LoanCancelGetRequestDTO request) {
        String loanNo = request == null || request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYear = request == null || request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYear.matches("[0-9]{4}")) {
            throw new BadRequestException("loan_no and loan_year must each contain four digits");
        }

        logger.infof("Retrieving loan cancellation details for %s/%s", loanNo, loanYear);
        try (Response response = dataAccessClient.getLoanCancelInfo(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<LoanCancelGetResponseDTO>>() {});
            }

            logger.errorf("Loan cancellation data access request failed with HTTP status %d", response.getStatus());
            LoanCancelGetResponseDTO error = new LoanCancelGetResponseDTO();
            error.setErrorMessage("Unable to retrieve loan details");
            error.setmBoolean(true);
            return List.of(error);
        }
    }

    public List<LoanCancelPostResponseDTO> postLoanCancelInfo(LoanCancelPostRequestDTO request) {
        if (request == null) {
            return postErrorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        if (!loanNo.matches("[0-9]{4}") || request.getLoanYear() == null
                || !Short.toString(request.getLoanYear()).matches("[0-9]{4}")) {
            return postErrorResponse("loan_no and loan_year must each contain four digits");
        }

        logger.infof("Posting loan cancellation for %s/%s", loanNo, request.getLoanYear());
        try (Response response = dataAccessClient.postLoanCancelInfo(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<LoanCancelPostResponseDTO>>() {});
            }

            logger.errorf("Loan cancellation data access request failed with HTTP status %d",
                    response.getStatus());
            return postErrorResponse("Unable to cancel loan");
        }
    }

    private List<LoanCancelPostResponseDTO> postErrorResponse(String message) {
        LoanCancelPostResponseDTO response = new LoanCancelPostResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }
}

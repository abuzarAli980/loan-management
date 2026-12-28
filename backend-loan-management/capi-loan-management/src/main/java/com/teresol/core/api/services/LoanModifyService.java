package com.teresol.core.api.services;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.LoanModifyGetResponseDTO;
import com.teresol.core.api.dto.LoanModifyPostRequestDTO;
import com.teresol.core.api.dto.LoanModifyPostResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanModifyService {

    @Inject
    Logger logger;

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    public List<LoanModifyGetResponseDTO> getLoanModifyInfo(LoanModifyGetRequestDTO request) {
        if (request == null) {
            return getErrorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYear = request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYear.matches("[0-9]{4}")) {
            return getErrorResponse("loan_no and loan_year must each contain four digits");
        }

        logger.infof("Retrieving loan details for %s/%s", loanNo, loanYear);
        try (Response dataAccessResponse = dataAccessClient.getLoanModifyInfo(request)) {
            if (dataAccessResponse.getStatus() == Response.Status.OK.getStatusCode()) {
                return dataAccessResponse.readEntity(new GenericType<List<LoanModifyGetResponseDTO>>() {});
            }

            logger.errorf("Loan modification data access request failed with HTTP status %d",
                    dataAccessResponse.getStatus());
            if (dataAccessResponse.getStatus() == Response.Status.NOT_FOUND.getStatusCode()) {
                return getErrorResponse("Loan " + loanNo + "/" + loanYear + " was not found or is not active");
            }
            return getErrorResponse("Unable to retrieve loan details");
        }
    }

    public List<LoanModifyPostResponseDTO> postLoanModifyInfo(LoanModifyPostRequestDTO request) {
        if (request == null) {
            return postErrorResponse("Request is required");
        }

        String loanNo = request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        if (!loanNo.matches("[0-9]{4}") || request.getLoanYear() == null
                || !Short.toString(request.getLoanYear()).matches("[0-9]{4}")) {
            return postErrorResponse("loan_no and loan_year must each contain four digits");
        }

        logger.infof("Posting loan modification for %s/%s", loanNo, request.getLoanYear());
        try (Response response = dataAccessClient.postLoanModifyInfo(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<LoanModifyPostResponseDTO>>() {});
            }

            logger.errorf("Loan modification data access request failed with HTTP status %d",
                    response.getStatus());
            return postErrorResponse("Unable to modify loan");
        }
    }

    private List<LoanModifyPostResponseDTO> postErrorResponse(String message) {
        LoanModifyPostResponseDTO response = new LoanModifyPostResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }

    private List<LoanModifyGetResponseDTO> getErrorResponse(String message) {
        LoanModifyGetResponseDTO response = new LoanModifyGetResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }
}

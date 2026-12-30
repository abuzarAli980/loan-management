package com.teresol.core.api.services;

import com.teresol.core.api.dto.loan.LoanCancelGetRequestDTO;
import com.teresol.core.api.dto.loan.LoanCancelGetResponseDTO;
import com.teresol.core.api.dto.loan.LoanCancelPostRequestDTO;
import com.teresol.core.api.dto.loan.LoanCancelPostResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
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
            LoanCancelGetResponseDTO error = new LoanCancelGetResponseDTO();
            error.setErrorMessage("loan_no and loan_year must each contain four digits");
            error.setmBoolean(true);
            return List.of(error);
        }
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            LoanCancelGetResponseDTO error = new LoanCancelGetResponseDTO();
            error.setErrorMessage("branch_code must be 1 to 4 letters or digits");
            error.setmBoolean(true);
            return List.of(error);
        }

        logger.infof("Retrieving loan cancellation details for %s/%s", loanNo, loanYear);
        return dataAccessClient.getLoanCancelInfo(request);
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
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return postErrorResponse("branch_code must be 1 to 4 letters or digits");
        }

        logger.infof("Posting loan cancellation for %s/%s", loanNo, request.getLoanYear());
        return dataAccessClient.postLoanCancelInfo(request);
    }

    private List<LoanCancelPostResponseDTO> postErrorResponse(String message) {
        LoanCancelPostResponseDTO response = new LoanCancelPostResponseDTO();
        response.setErrorMessage(message);
        response.setmBoolean(true);
        return List.of(response);
    }
}

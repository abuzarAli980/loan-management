package com.teresol.core.api.services;

import com.teresol.core.api.dto.loan.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.loan.LoanModifyGetResponseDTO;
import com.teresol.core.api.dto.loan.LoanModifyPostRequestDTO;
import com.teresol.core.api.dto.loan.LoanModifyPostResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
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
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return getErrorResponse("branch_code must be 1 to 4 letters or digits");
        }

        logger.infof("Retrieving loan details for %s/%s", loanNo, loanYear);
        return dataAccessClient.getLoanModifyInfo(request);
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
        String branchCode = request.getBranchCode() == null ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            return postErrorResponse("branch_code must be 1 to 4 letters or digits");
        }

        logger.infof("Posting loan modification for %s/%s", loanNo, request.getLoanYear());
        return dataAccessClient.postLoanModifyInfo(request);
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

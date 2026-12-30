package com.teresol.core.api.services;

import com.teresol.core.api.dto.loan.LoanInquireGetRequestDTO;
import com.teresol.core.api.dto.loan.LoanInquireGetResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@RequestScoped
public class LoanInquireService {

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(LoanInquireGetRequestDTO request) {
        String branchCode = request == null || request.getBranchCode() == null
                ? "" : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            LoanInquireGetResponseDTO error = new LoanInquireGetResponseDTO();
            error.setErrorMessage("branch_code must be 1 to 4 letters or digits");
            error.setmBoolean(true);
            return List.of(error);
        }
        return dataAccessClient.getLoanInquireInfo(request);
    }
}

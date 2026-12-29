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
        return dataAccessClient.getLoanInquireInfo(request);
    }
}

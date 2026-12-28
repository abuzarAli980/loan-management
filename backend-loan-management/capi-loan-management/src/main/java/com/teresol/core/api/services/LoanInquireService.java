package com.teresol.core.api.services;

import com.teresol.core.api.dto.LoanInquireGetRequestDTO;
import com.teresol.core.api.dto.LoanInquireGetResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@RequestScoped
public class LoanInquireService {

    @Inject
    Logger logger;

    @Inject
    @RestClient
    LoanDataAccessClient dataAccessClient;

    public List<LoanInquireGetResponseDTO> getLoanInquireInfo(LoanInquireGetRequestDTO request) {
        try (Response response = dataAccessClient.getLoanInquireInfo(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<LoanInquireGetResponseDTO>>() {});
            }

            logger.errorf("Loan inquiry data access request failed with HTTP status %d", response.getStatus());
            return errorResponse("Unable to retrieve loan details");
        }
    }

    private List<LoanInquireGetResponseDTO> errorResponse(String message) {
        LoanInquireGetResponseDTO error = new LoanInquireGetResponseDTO();
        error.setErrorMessage(message);
        error.setmBoolean(true);
        return List.of(error);
    }
}

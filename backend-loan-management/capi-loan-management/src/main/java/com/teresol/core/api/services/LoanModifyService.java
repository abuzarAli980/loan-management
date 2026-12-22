package com.teresol.core.api.services;

import com.teresol.core.api.dto.LoanModifyGetRequestDTO;
import com.teresol.core.api.dto.LoanModifyGetResponseDTO;
import com.teresol.core.api.webclient.LoanDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MediaType;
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
        String loanNo = request == null || request.getLoanNo() == null ? "" : request.getLoanNo().trim();
        String loanYear = request == null || request.getLoanYear() == null ? "" : request.getLoanYear().trim();
        if (!loanNo.matches("[0-9]{4}") || !loanYear.matches("[0-9]{4}")) {
            throw new BadRequestException("loan_no and loan_year must each contain four digits");
        }

        logger.infof("Retrieving loan details for %s/%s", loanNo, loanYear);
        try (Response dataAccessResponse = dataAccessClient.getLoanModifyInfo(request)) {
            if (dataAccessResponse.getStatus() == Response.Status.OK.getStatusCode()) {
                return dataAccessResponse.readEntity(new GenericType<List<LoanModifyGetResponseDTO>>() {});
            }

            Response.ResponseBuilder errorResponse = Response.status(dataAccessResponse.getStatus());
            if (dataAccessResponse.hasEntity()) {
                errorResponse.entity(dataAccessResponse.readEntity(byte[].class));
                String mediaType = dataAccessResponse.getMediaType() == null
                        ? MediaType.TEXT_PLAIN
                        : dataAccessResponse.getMediaType().toString();
                errorResponse.type(mediaType);
            }
            throw new WebApplicationException(errorResponse.build());
        }
    }
}

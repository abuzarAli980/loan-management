package com.teresol.core.api.services;

import com.teresol.core.api.dto.BookLoanRequestDTO;
import com.teresol.core.api.dto.LoanBookRequestDTO;
import com.teresol.core.api.webclient.LoanBookDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@RequestScoped
public class LoanBookService {

    @Inject
    @RestClient
    LoanBookDataAccessClient dataAccessClient;

    public Response getAccountTitle(LoanBookRequestDTO request) {
        return forward(dataAccessClient.getAccountTitle(request));
    }

    public Response getLimitsInfo(LoanBookRequestDTO request) {
        return forward(dataAccessClient.getLimitsInfo(request));
    }

    public Response getAllBaseRate() {
        return forward(dataAccessClient.getAllBaseRate());
    }

    public Response bookLoan(BookLoanRequestDTO request) {
        return forward(dataAccessClient.bookLoan(request));
    }

    // Passes the data access status and body back to the caller
    private Response forward(Response dataAccessResponse) {
        try (Response response = dataAccessResponse) {
            Response.ResponseBuilder result = Response.status(response.getStatus());
            if (response.hasEntity()) {
                MediaType type = response.getMediaType();
                result.entity(response.readEntity(byte[].class))
                        .type(type == null ? MediaType.TEXT_PLAIN_TYPE : type);
            }
            return result.build();
        }
    }
}
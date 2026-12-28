package com.teresol.core.api.services;

import com.teresol.core.api.dto.BookLoanRequestDTO;
import com.teresol.core.api.dto.LoanBookErrorResponseDTO;
import com.teresol.core.api.dto.LoanBookRequestDTO;
import com.teresol.core.api.webclient.LoanBookDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.function.Supplier;

@RequestScoped
public class LoanBookService {

    @Inject
    @RestClient
    LoanBookDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    public Response getAccountTitle(LoanBookRequestDTO request) {
        return forward(() -> dataAccessClient.getAccountTitle(request), false);
    }

    public Response getLimitsInfo(LoanBookRequestDTO request) {
        return forward(() -> dataAccessClient.getLimitsInfo(request), false);
    }

    public Response getAllBaseRate() {
        return forward(() -> dataAccessClient.getAllBaseRate(), true);
    }

    public Response bookLoan(BookLoanRequestDTO request) {
        return forward(() -> dataAccessClient.bookLoan(request), false);
    }

    // Passes the data access body back; any failure becomes a 200 with an error
    // message
    private Response forward(Supplier<Response> call, boolean isList) {
        try (Response response = call.get()) {
            if (response.getStatus() == Response.Status.OK.getStatusCode() && response.hasEntity()) {
                MediaType type = response.getMediaType();
                return Response.ok(response.readEntity(byte[].class),
                        type == null ? MediaType.APPLICATION_JSON_TYPE : type).build();
            }
            logger.error("Data access returned status " + response.getStatus());
        } catch (Exception e) {
            logger.error("Unable to call data access", e);
        }
        LoanBookErrorResponseDTO error = LoanBookErrorResponseDTO.error("Unable to process the request");
        Object body = isList ? List.of(error) : error;
        return Response.ok(body, MediaType.APPLICATION_JSON_TYPE).build();
    }
}
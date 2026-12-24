package com.teresol.core.api.services;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;
import com.teresol.core.api.webclient.LimitAssignDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@RequestScoped
public class LimitAssignService {

    @Inject
    @RestClient
    LimitAssignDataAccessClient dataAccessClient;

    // Read
    public Response getLimit(LimitAssignRequestDTO request) {
        return forward(dataAccessClient.getLimit(request));
    }

    // Update
    public Response updateLimit(UpdateLimitRequestDTO request) {
        return forward(dataAccessClient.updateLimit(request));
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
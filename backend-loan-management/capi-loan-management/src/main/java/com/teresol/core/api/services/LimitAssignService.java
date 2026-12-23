package com.teresol.core.api.services;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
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

    // Read: passes the data access status and body back to the caller
    public Response getLimit(LimitAssignRequestDTO request) {
        try (Response response = dataAccessClient.getLimit(request)) {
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
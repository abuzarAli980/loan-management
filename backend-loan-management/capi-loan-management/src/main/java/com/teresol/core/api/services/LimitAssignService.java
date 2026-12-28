package com.teresol.core.api.services;

import com.teresol.core.api.dto.LimitAssignRequestDTO;
import com.teresol.core.api.dto.LimitAssignResponseDTO;
import com.teresol.core.api.dto.UpdateLimitRequestDTO;
import com.teresol.core.api.dto.UpdateLimitResponseDTO;
import com.teresol.core.api.webclient.LimitAssignDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

import java.util.function.Supplier;

@RequestScoped
public class LimitAssignService {

    @Inject
    @RestClient
    LimitAssignDataAccessClient dataAccessClient;

    @Inject
    Logger logger;

    // Read
    public Response getLimit(LimitAssignRequestDTO request) {
        return forward(() -> dataAccessClient.getLimit(request),
                LimitAssignResponseDTO.error("Unable to fetch limit"));
    }

    // Update
    public Response updateLimit(UpdateLimitRequestDTO request) {
        return forward(() -> dataAccessClient.updateLimit(request),
                UpdateLimitResponseDTO.error("Unable to update limit"));
    }

    // Passes the data access body back; any failure becomes a 200 with an error
    // message
    private Response forward(Supplier<Response> call, Object error) {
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
        return Response.ok(error, MediaType.APPLICATION_JSON_TYPE).build();
    }
}
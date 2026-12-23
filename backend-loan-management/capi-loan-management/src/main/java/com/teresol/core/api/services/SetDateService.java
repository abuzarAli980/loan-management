package com.teresol.core.api.services;

import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.SystemDateResponseDTO;
import com.teresol.core.api.dto.UpdateDateRequestDTO;
import com.teresol.core.api.webclient.SetDateDataAccessClient;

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
public class SetDateService {

    @Inject
    Logger logger;

    @Inject
    @RestClient
    SetDateDataAccessClient dataAccessClient;

    public List<SystemDateResponseDTO> getSystemDate(SystemDateRequestDTO request) {
        String branchCode = request == null || request.getBranchCode() == null
                ? ""
                : request.getBranchCode().trim();
        if (!branchCode.matches("[A-Za-z0-9]{1,4}")) {
            throw new BadRequestException("branchCode must be 1 to 4 letters or digits");
        }
        request.setBranchCode(branchCode);

        logger.infof("Retrieving system date for branch %s", branchCode);
        try (Response dataAccessResponse = dataAccessClient.getSystemDate(request)) {
            if (dataAccessResponse.getStatus() == Response.Status.OK.getStatusCode()) {
                return dataAccessResponse.readEntity(new GenericType<List<SystemDateResponseDTO>>() {
                });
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

    // Update: passes the data access status and body back to the caller
    public Response updateSystemDate(UpdateDateRequestDTO request) {
        try (Response response = dataAccessClient.updateSystemDate(request)) {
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
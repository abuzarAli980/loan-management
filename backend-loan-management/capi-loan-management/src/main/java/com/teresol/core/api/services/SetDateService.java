package com.teresol.core.api.services;

import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.SystemDateResponseDTO;
import com.teresol.core.api.dto.UpdateDateRequestDTO;
import com.teresol.core.api.dto.UpdateDateResponseDTO;
import com.teresol.core.api.webclient.SetDateDataAccessClient;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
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
            return List.of(SystemDateResponseDTO.error("branchCode must be 1 to 4 letters or digits"));
        }
        request.setBranchCode(branchCode);

        logger.infof("Retrieving system date for branch %s", branchCode);
        try (Response response = dataAccessClient.getSystemDate(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode()) {
                return response.readEntity(new GenericType<List<SystemDateResponseDTO>>() {
                });
            }
            logger.error("Data access returned status " + response.getStatus());
        } catch (Exception e) {
            logger.error("Unable to call data access", e);
        }
        return List.of(SystemDateResponseDTO.error("Unable to fetch system date"));
    }

    // Update: passes the data access body back; any failure becomes a 200 with an
    // error message
    public Response updateSystemDate(UpdateDateRequestDTO request) {
        try (Response response = dataAccessClient.updateSystemDate(request)) {
            if (response.getStatus() == Response.Status.OK.getStatusCode() && response.hasEntity()) {
                MediaType type = response.getMediaType();
                return Response.ok(response.readEntity(byte[].class),
                        type == null ? MediaType.APPLICATION_JSON_TYPE : type).build();
            }
            logger.error("Data access returned status " + response.getStatus());
        } catch (Exception e) {
            logger.error("Unable to call data access", e);
        }
        return Response.ok(UpdateDateResponseDTO.error("Unable to update system date"),
                MediaType.APPLICATION_JSON_TYPE).build();
    }
}
package com.teresol.dataaccess.ms.web;

import java.sql.SQLException;
import java.util.List;

import com.teresol.dataaccess.ms.dto.session.SessionStatusRequestDTO;
import com.teresol.dataaccess.ms.dto.session.SessionStatusResponseDTO;
import com.teresol.dataaccess.ms.dto.session.UserProfileRequestDTO;
import com.teresol.dataaccess.ms.dto.session.UserProfileResponseDTO;
import com.teresol.dataaccess.ms.services.UserSessionService;

import io.smallrye.common.annotation.Blocking;
import jakarta.inject.Inject;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.jboss.logging.Logger;

@Path("/data-access")
public class UserSessionResource {

    @Inject
    UserSessionService userSessionService;

    @Inject
    Logger logger;

    @GET
    @Path("/da_getUserProfile")
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    @Operation(summary = "Fetch active user operational profile and rights by keycloak_sub_id")
    public List<UserProfileResponseDTO> getUserProfile(@BeanParam UserProfileRequestDTO request) {
        try {
            return userSessionService.getUserProfile(request);
        } catch (SQLException e) {
            logger.error("Failed to retrieve user profile", e);
            return List.of(UserProfileResponseDTO.error("Unable to fetch user profile"));
        }
    }

    @PUT
    @Path("/da_signOn")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    @Operation(summary = "Record user sign-on status and login timestamp")
    public List<SessionStatusResponseDTO> signOn(SessionStatusRequestDTO request) {
        try {
            return userSessionService.signOn(request);
        } catch (SQLException e) {
            logger.error("Failed to record user sign-on", e);
            return List.of(SessionStatusResponseDTO.error("Unable to record sign-on"));
        }
    }

    @PUT
    @Path("/da_signOff")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Blocking
    @Operation(summary = "Record user sign-off status")
    public List<SessionStatusResponseDTO> signOff(SessionStatusRequestDTO request) {
        try {
            return userSessionService.signOff(request);
        } catch (SQLException e) {
            logger.error("Failed to record user sign-off", e);
            return List.of(SessionStatusResponseDTO.error("Unable to record sign-off"));
        }
    }
}

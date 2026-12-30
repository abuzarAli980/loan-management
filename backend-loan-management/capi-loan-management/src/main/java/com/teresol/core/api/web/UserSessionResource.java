package com.teresol.core.api.web;

import java.util.List;

import com.teresol.core.api.dto.session.SessionStatusResponseDTO;
import com.teresol.core.api.dto.session.UserProfileResponseDTO;
import com.teresol.core.api.services.UserSessionService;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/capi")
@Authenticated
public class UserSessionResource {

    @Inject
    UserSessionService userSessionService;

    @Inject
    JsonWebToken jwt;

    @GET
    @Path("/user-activities")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get active user operational profile and allowed activities from DB2 via verified JWT sub")
    @APIResponse(
            responseCode = "200",
            description = "User profile and rights",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = UserProfileResponseDTO.class)))
    public List<UserProfileResponseDTO> getUserActivities() {
        return userSessionService.getUserProfile(jwt);
    }

    @PUT
    @Path("/session/sign-on")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Record user sign-on (LOGGED_IN + last_login_date) in DB2 via verified JWT sub")
    @APIResponse(
            responseCode = "200",
            description = "Sign-on status",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = SessionStatusResponseDTO.class)))
    public List<SessionStatusResponseDTO> signOn() {
        return userSessionService.signOn(jwt);
    }

    @PUT
    @Path("/session/sign-off")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Record user sign-off (LOGGED_OUT) in DB2 via verified JWT sub")
    @APIResponse(
            responseCode = "200",
            description = "Sign-off status",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = SessionStatusResponseDTO.class)))
    public List<SessionStatusResponseDTO> signOff() {
        return userSessionService.signOff(jwt);
    }
}

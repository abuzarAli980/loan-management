package com.teresol.core.api.webclient;

import java.util.List;

import com.teresol.core.api.dto.session.SessionStatusRequestDTO;
import com.teresol.core.api.dto.session.SessionStatusResponseDTO;
import com.teresol.core.api.dto.session.UserProfileRequestDTO;
import com.teresol.core.api.dto.session.UserProfileResponseDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "data-access")
public interface UserSessionDataAccessClient {

    @GET
    @Path("/da_getUserProfile")
    @Produces(MediaType.APPLICATION_JSON)
    List<UserProfileResponseDTO> getUserProfile(@BeanParam UserProfileRequestDTO request);

    @PUT
    @Path("/da_signOn")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<SessionStatusResponseDTO> signOn(SessionStatusRequestDTO request);

    @PUT
    @Path("/da_signOff")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    List<SessionStatusResponseDTO> signOff(SessionStatusRequestDTO request);
}

package com.teresol.core.api.webclient;

import com.teresol.core.api.dto.SystemDateRequestDTO;
import com.teresol.core.api.dto.UpdateDateRequestDTO;

import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@RegisterRestClient(configKey = "data-access")
@Path("/")
public interface SetDateDataAccessClient {

    @GET
    @Path("/da_getSystemDate")
    @Produces(MediaType.APPLICATION_JSON)
    Response getSystemDate(@BeanParam SystemDateRequestDTO request);

    @PUT
    @Path("/da_updateSystemDate")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    Response updateSystemDate(UpdateDateRequestDTO request);
}